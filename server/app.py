"""GerakPulih pose server: POST /pose -> 17 titik tubuh COCO (x, y, skor).

Model: ViTPose base (usyd-community/vitpose-base, Apache-2.0, 90M parameter).
Detektor orang (RT-DETR) opsional: default memakai seluruh frame sebagai
kotak orang, karena pasien duduk sendirian di tengah frame (lebih cepat di CPU).
"""
import io
import os
import time

import torch
from fastapi import FastAPI, File, Header, HTTPException, UploadFile
from PIL import Image
from transformers import AutoProcessor, RTDetrForObjectDetection, VitPoseForPoseEstimation

POSE_MODEL = os.getenv("POSE_MODEL", "usyd-community/vitpose-base")
USE_DETECTOR = os.getenv("USE_DETECTOR", "0") == "1"
DETECTOR_MODEL = os.getenv("DETECTOR_MODEL", "PekingU/rtdetr_r50vd_coco_o365")
API_KEY = os.getenv("API_KEY")  # isi lewat Settings > Secrets di Space
MAX_SIDE = int(os.getenv("MAX_SIDE", "640"))

KEYPOINT_NAMES = [
    "nose", "left_eye", "right_eye", "left_ear", "right_ear",
    "left_shoulder", "right_shoulder", "left_elbow", "right_elbow",
    "left_wrist", "right_wrist", "left_hip", "right_hip",
    "left_knee", "right_knee", "left_ankle", "right_ankle",
]

torch.set_num_threads(max(1, os.cpu_count() or 1))
pose_processor = AutoProcessor.from_pretrained(POSE_MODEL)
pose_model = VitPoseForPoseEstimation.from_pretrained(POSE_MODEL).eval()
IS_PLUS = "plus" in POSE_MODEL

det_processor = det_model = None
if USE_DETECTOR:
    det_processor = AutoProcessor.from_pretrained(DETECTOR_MODEL)
    det_model = RTDetrForObjectDetection.from_pretrained(DETECTOR_MODEL).eval()

app = FastAPI(title="GerakPulih Pose API")


def person_box(image: Image.Image):
    """Kotak orang format COCO [x, y, w, h]. Tanpa detektor: seluruh frame."""
    if det_model is not None:
        inputs = det_processor(images=image, return_tensors="pt")
        with torch.no_grad():
            out = det_model(**inputs)
        res = det_processor.post_process_object_detection(
            out, target_sizes=torch.tensor([(image.height, image.width)]), threshold=0.3
        )[0]
        boxes = res["boxes"][res["labels"] == 0]
        scores = res["scores"][res["labels"] == 0]
        if len(boxes):
            x1, y1, x2, y2 = boxes[scores.argmax()].tolist()
            return [x1, y1, x2 - x1, y2 - y1]
        return None
    return [0.0, 0.0, float(image.width), float(image.height)]


@app.get("/")
def health():
    return {"status": "ok", "model": POSE_MODEL, "detector": USE_DETECTOR}


@app.post("/pose")
async def pose(image: UploadFile = File(...), x_api_key: str | None = Header(default=None)):
    if API_KEY and x_api_key != API_KEY:
        raise HTTPException(status_code=401, detail="API key salah")
    t0 = time.perf_counter()
    try:
        img = Image.open(io.BytesIO(await image.read())).convert("RGB")
    except Exception:
        raise HTTPException(status_code=400, detail="Gambar tidak valid")
    orig_w, orig_h = img.size
    scale = min(1.0, MAX_SIDE / max(orig_w, orig_h))
    if scale < 1.0:
        img = img.resize((round(orig_w * scale), round(orig_h * scale)))

    box = person_box(img)
    if box is None:
        return {"width": orig_w, "height": orig_h, "person": False, "keypoints": [],
                "latency_ms": round((time.perf_counter() - t0) * 1000)}

    boxes = [[box]]
    inputs = pose_processor(img, boxes=boxes, return_tensors="pt")
    kwargs = {"dataset_index": torch.tensor([0])} if IS_PLUS else {}
    with torch.no_grad():
        out = pose_model(**inputs, **kwargs)
    result = pose_processor.post_process_pose_estimation(out, boxes=boxes)[0][0]

    keypoints = [
        {"name": n, "x": float(x) / scale, "y": float(y) / scale, "score": float(s)}
        for n, (x, y), s in zip(KEYPOINT_NAMES, result["keypoints"].tolist(), result["scores"].tolist())
    ]
    return {"width": orig_w, "height": orig_h, "person": True, "keypoints": keypoints,
            "latency_ms": round((time.perf_counter() - t0) * 1000)}

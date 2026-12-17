"""GerakPulih pose API versi Gradio untuk Space ZeroGPU (gratis, kuota GPU harian kecil).

Input: string base64 dari JPEG. Output: JSON 17 titik tubuh, sama dengan versi FastAPI.
"""
import base64
import io

import gradio as gr
import spaces
import torch
from PIL import Image
from transformers import AutoProcessor, VitPoseForPoseEstimation

MODEL = "usyd-community/vitpose-base"
NAMES = [
    "nose", "left_eye", "right_eye", "left_ear", "right_ear",
    "left_shoulder", "right_shoulder", "left_elbow", "right_elbow",
    "left_wrist", "right_wrist", "left_hip", "right_hip",
    "left_knee", "right_knee", "left_ankle", "right_ankle",
]

processor = AutoProcessor.from_pretrained(MODEL)
model = VitPoseForPoseEstimation.from_pretrained(MODEL).to("cuda").eval()


@spaces.GPU(duration=10)
def pose(image_b64: str) -> dict:
    img = Image.open(io.BytesIO(base64.b64decode(image_b64))).convert("RGB")
    boxes = [[[0, 0, img.width, img.height]]]
    inputs = processor(img, boxes=boxes, return_tensors="pt").to("cuda")
    with torch.no_grad():
        out = model(**inputs)
    r = processor.post_process_pose_estimation(out, boxes=boxes)[0][0]
    kps = [{"name": n, "x": float(x), "y": float(y), "score": float(s)}
           for n, (x, y), s in zip(NAMES, r["keypoints"].tolist(), r["scores"].tolist())]
    return {"width": img.width, "height": img.height, "person": True, "keypoints": kps}


demo = gr.Interface(fn=pose, inputs=gr.Textbox(label="JPEG base64"), outputs=gr.JSON(), api_name="pose")
demo.launch()

"""Tes cepat ViTPose base tanpa server: python test_pose.py foto.jpg"""
import sys

import torch
from PIL import Image
from transformers import AutoProcessor, VitPoseForPoseEstimation

MODEL = "usyd-community/vitpose-base"
image = Image.open(sys.argv[1]).convert("RGB")
processor = AutoProcessor.from_pretrained(MODEL)
model = VitPoseForPoseEstimation.from_pretrained(MODEL).eval()

# Pasien duduk sendirian di tengah frame, jadi seluruh gambar dipakai sebagai kotak orang [x, y, w, h]
boxes = [[[0, 0, image.width, image.height]]]
inputs = processor(image, boxes=boxes, return_tensors="pt")
with torch.no_grad():
    outputs = model(**inputs)
result = processor.post_process_pose_estimation(outputs, boxes=boxes)[0][0]

for label, (x, y), score in zip(result["labels"].tolist(), result["keypoints"].tolist(), result["scores"].tolist()):
    print(f"{model.config.id2label[label]:>14}: x={x:7.1f} y={y:7.1f} skor={score:.2f}")

from pathlib import Path
import subprocess
import sys

BASE = Path(__file__).parent.parent
REFERENCES = BASE / "references"

def extract_reference(video_path):
    video = Path(video_path)

    if not video.is_absolute():
        video = BASE / video

    if not video.exists():
        print("ERROR: Video file not found!")
        return

    REFERENCES.mkdir(exist_ok=True)

    output = REFERENCES / f"{video.stem}_reference.jpg"

    command = [
        "ffmpeg",
        "-y",
        "-sseof", "-1",
        "-i", str(video),
        "-frames:v", "1",
        "-q:v", "2",
        str(output)
    ]

    result = subprocess.run(command)

    if result.returncode == 0 and output.exists():
        print("REFERENCE IMAGE CREATED!")
        print(f"Saved to: {output}")
    else:
        print("ERROR: Could not create reference image.")

if __name__ == "__main__":
    if len(sys.argv) < 2:
        print("Usage: python scripts/reference_image.py VIDEO_PATH")
    else:
        extract_reference(sys.argv[1])


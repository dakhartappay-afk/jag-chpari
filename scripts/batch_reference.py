from pathlib import Path
from reference_image import extract_reference

BASE = Path(__file__).parent.parent
VIDEO_FOLDER = BASE / "videos" / "story1"

videos = sorted(VIDEO_FOLDER.glob("*.mp4"))

if not videos:
    print("No video files found!")
else:
    print(f"Found {len(videos)} videos")

    for video in videos:
        print(f"\nProcessing: {video.name}")
        extract_reference(str(video))

    print("\nALL REFERENCE IMAGES PROCESSED!")

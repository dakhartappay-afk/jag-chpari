from pathlib import Path
import subprocess

parts = sorted(Path("videos/parts").glob("*.mp4"))

if len(parts) < 2:
    print("مهرباني وکړئ لږ تر لږه دوه MP4 ویډیوګانې په videos/parts کې واچوئ.")
    raise SystemExit

with open("videos/list.txt", "w") as f:
    for video in parts:
        f.write(f"file '{video.resolve()}'\n")

subprocess.run([
    "ffmpeg", "-f", "concat", "-safe", "0",
    "-i", "videos/list.txt", "-c", "copy",
    "-y", "output/final_video.mp4"
], check=True)

print("بریالۍ شوه! output/final_video.mp4")

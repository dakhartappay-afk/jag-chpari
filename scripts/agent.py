from pathlib import Path
import re
import subprocess
import shutil

BASE = Path(__file__).parent.parent
VIDEO_DIR = BASE / "videos" / "story1"
REFERENCE_DIR = BASE / "references"
PROMPT_FILE = BASE / "prompts" / "advanced_flow_prompts.txt"
PHONE_DIR = Path.home() / "storage" / "shared" / "AI_References"

VIDEO_DIR.mkdir(parents=True, exist_ok=True)
REFERENCE_DIR.mkdir(exist_ok=True)

prompts_text = PROMPT_FILE.read_text(encoding="utf-8")

blocks = re.split(
    r"(?=SCENE \d+ - GOOGLE FLOW VIDEO PROMPT)",
    prompts_text
)

prompts = {}
for block in blocks:
    match = re.search(r"SCENE (\d+) - GOOGLE FLOW VIDEO PROMPT", block)
    if match:
        prompts[int(match.group(1))] = block.strip()

videos = sorted(
    VIDEO_DIR.glob("*.mp4"),
    key=lambda p: int(p.stem) if p.stem.isdigit() else 0
)

print("\n================================")
print("       AI VIDEO AGENT")
print("================================")

count = len(videos)
print(f"Videos found: {count}")

if count > 0:
    latest = videos[-1]
    number = int(latest.stem) if latest.stem.isdigit() else count

    reference = REFERENCE_DIR / f"{latest.stem}_reference.jpg"

    command = [
        "ffmpeg", "-y",
        "-sseof", "-1",
        "-i", str(latest),
        "-frames:v", "1",
        "-update", "1",
        "-q:v", "2",
        str(reference)
    ]

    result = subprocess.run(
        command,
        stdout=subprocess.DEVNULL,
        stderr=subprocess.DEVNULL
    )

    if result.returncode == 0 and reference.exists():
        print("Reference image: CREATED")

        try:
            PHONE_DIR.mkdir(parents=True, exist_ok=True)
            shutil.copy2(reference, PHONE_DIR / reference.name)
            print(f"Copied to phone: {PHONE_DIR}")
        except Exception as error:
            print(f"Phone copy unavailable: {error}")
    else:
        print("WARNING: Reference image could not be created.")

    next_scene = number + 1
else:
    next_scene = 1

if next_scene in prompts:
    print(f"\nNEXT SCENE: {next_scene}")
    print("\n" + prompts[next_scene])
    print("\nUse the latest reference image in Google Flow.")
    print("================================\n")
elif next_scene > len(prompts):
    print("\nALL STORY SCENES COMPLETED!")
    print("================================\n")
else:
    print("\nNo prompt found for the next scene.")

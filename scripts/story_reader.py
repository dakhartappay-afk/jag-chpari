from pathlib import Path
import re

BASE = Path(__file__).parent.parent
story_file = BASE / "story.txt"
output_file = BASE / "prompts" / "story_scenes.txt"

story = story_file.read_text(encoding="utf-8").strip()
scenes = [s.strip() for s in re.split(r'(?<=[.!؟])\s*', story) if s.strip()]

with output_file.open("w", encoding="utf-8") as f:
    for i, scene in enumerate(scenes, 1):
        f.write(f"SCENE {i}\n")
        f.write(scene + "\n")
        f.write("-" * 40 + "\n")

print("AI VIDEO AGENT: READY")
print(f"Scenes created: {len(scenes)}")
print(f"Saved to: {output_file}")

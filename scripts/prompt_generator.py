from pathlib import Path
import re

BASE = Path(__file__).parent.parent
SCENES_FILE = BASE / "prompts" / "story_scenes.txt"
OUTPUT_FILE = BASE / "prompts" / "flow_prompts.txt"

content = SCENES_FILE.read_text(encoding="utf-8")
scenes = re.findall(
    r"SCENE \d+\n(.*?)(?=\n-+\n|\Z)",
    content,
    re.S
)

style = """
Create an ultra-realistic cinematic video, vertical 9:16,
duration 10 seconds, natural human movements, realistic lighting,
professional DSLR camera quality.

CHARACTER CONSISTENCY:
The same young Afghan man must appear in every scene.
Keep exactly the same face, hairstyle, age, body proportions
and clothing throughout all scenes.

No background music. No subtitles. No extra people unless
the scene specifically requires them.
"""

with OUTPUT_FILE.open("w", encoding="utf-8") as f:
    for i, scene in enumerate(scenes, 1):
        f.write(f"\n{'=' * 50}\n")
        f.write(f"SCENE {i} - GOOGLE FLOW PROMPT\n")
        f.write(f"{'=' * 50}\n")
        f.write(style.strip() + "\n\n")
        f.write("SCENE DESCRIPTION (Pashto):\n")
        f.write(scene.strip() + "\n")

print("PROMPT GENERATOR: READY")
print(f"Prompts created: {len(scenes)}")
print(f"Saved to: {OUTPUT_FILE}")

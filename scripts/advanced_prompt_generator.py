from pathlib import Path
import re

BASE = Path(__file__).parent.parent
SCENES_FILE = BASE / "prompts" / "story_scenes.txt"
OUTPUT_FILE = BASE / "prompts" / "advanced_flow_prompts.txt"

content = SCENES_FILE.read_text(encoding="utf-8")
scenes = re.findall(r"SCENE \d+\n(.*?)(?=\n-+\n|\Z)", content, re.S)

scene_prompts = [
"""A young Afghan man leaves his peaceful mountain village to travel to a distant country in search of work. Show him walking along a dusty village road with a small travel bag over his shoulder. Traditional Afghan houses and distant mountains are visible behind him. Begin with a wide cinematic establishing shot, then slowly move the camera closer as he walks away from his home. His expression is serious and emotional, showing hope and uncertainty about the future.""",

"""The same young Afghan man works hard at a construction site in a foreign country to support his family back home. Show him carrying building materials and working with determination under the warm afternoon sun. Capture realistic physical effort, dust in the air, and a brief close-up of his tired but determined face. Use a cinematic medium shot followed by a slow tracking camera movement. His clothing remains the same underneath a simple work safety vest and helmet.""",

"""At night, the same young Afghan man sits quietly beside the window of his small rented room. He looks up at the starry night sky, remembering his mother and his home. Soft moonlight enters through the window and gently illuminates his face. Show the scene first from behind his shoulder, then slowly move toward his thoughtful face. Create a quiet, emotional atmosphere with realistic nighttime lighting.""",

"""A cinematic close-up of the same young Afghan man's face as his eyes slowly fill with tears. One tear gently rolls down his cheek. His lips tremble slightly as he remembers his mother and family far away. Keep his facial appearance natural and realistic. Use a very slow camera push-in, shallow depth of field, and soft window light. Focus on subtle facial expressions and genuine emotion.""",

"""The same young Afghan man stands beside his room's window at early morning. The first warm sunlight touches his face as he looks toward the distant horizon with renewed hope. He quietly makes a promise to himself to return to Afghanistan one day and fulfill his family's dreams. Slowly move the camera from a side profile to a hopeful close-up, ending with a wide view of the morning sky. The mood is emotional but inspiring."""
]

if len(scenes) != len(scene_prompts):
    raise ValueError(
        f"Expected {len(scene_prompts)} scenes, but found {len(scenes)}."
    )

character = """
CHARACTER IDENTITY:
One consistent young Afghan man, approximately 25 years old,
natural Afghan appearance, short dark hair, neatly trimmed beard,
wearing the same dark olive jacket, charcoal shirt, dark trousers
and worn shoes throughout the story.
Preserve exactly the same face, hairstyle, age and body proportions
in every scene. Use the previous scene's final frame as a visual
reference when generating the next scene.

VIDEO STYLE:
Ultra-realistic cinematic live-action, vertical 9:16,
10 seconds, professional DSLR quality, natural human movement,
realistic skin texture, detailed environment, cinematic lighting,
smooth camera movement, natural colors.

No background music, no subtitles, no logos, no watermarks.
No cartoon or artificial-looking characters.
"""

with OUTPUT_FILE.open("w", encoding="utf-8") as f:
    for i, (scene, prompt) in enumerate(zip(scenes, scene_prompts), 1):
        f.write("=" * 60 + "\n")
        f.write(f"SCENE {i} - GOOGLE FLOW VIDEO PROMPT\n")
        f.write("=" * 60 + "\n\n")
        f.write(character.strip() + "\n\n")
        f.write("SCENE ACTION:\n")
        f.write(prompt.strip() + "\n\n")
        f.write("ORIGINAL PASHTO STORY:\n")
        f.write(scene.strip() + "\n\n")

print("ADVANCED PROMPT GENERATOR: READY")
print(f"Complete English prompts created: {len(scenes)}")
print(f"Saved to: {OUTPUT_FILE}")

from pathlib import Path

BASE = Path(__file__).parent

folders = [
    "prompts",
    "scripts",
    "videos",
    "audio",
    "output"
]

for folder in folders:
    (BASE / folder).mkdir(exist_ok=True)

print("================================")
print("   AI VIDEO AGENT")
print("================================")
print("Status: READY")
print("Python: READY")
print("Folders: READY")
print("Next: AI video generation")

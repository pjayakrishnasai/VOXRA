# VOXRA Character Management System
from typing import Dict, Any, List

AVAILABLE_CHARACTERS: List[Dict[str, Any]] = [
    {
        "id": "alex",
        "name": "Alex",
        "type": "Realistic",
        "gender": "Male",
        "img_path": "characters/alex/base.png",
        "style": "professional and confident",
        "voice_preference_male": "en-US-GuyNeural",
        "personality": "Confident, direct, analytical, optimal for business proposals.",
        "avatar_rgb": [0, 80, 255]
    },
    {
        "id": "maya",
        "name": "Maya",
        "type": "Realistic",
        "gender": "Female",
        "img_path": "characters/maya/base.png",
        "style": "friendly and engaging",
        "voice_preference_female": "en-US-AriaNeural",
        "personality": "Upbeat, descriptive, warm, optimal for content marketing and tutorials.",
        "avatar_rgb": [255, 61, 127]
    },
    {
        "id": "news_anchor",
        "name": "News Anchor",
        "type": "Professional",
        "gender": "Universal",
        "img_path": "characters/news_anchor/base.png",
        "style": "formal broadcast news style",
        "voice_preference_male": "en-US-AndrewNeural",
        "voice_preference_female": "en-GB-SoniaNeural",
        "personality": "Broadcaster inflection, newsdesk presentation tones, authoritative.",
        "avatar_rgb": [26, 54, 93]
    },
    {
        "id": "teacher",
        "name": "Teacher",
        "type": "Professional",
        "gender": "Female",
        "img_path": "characters/teacher_f/base.png",
        "style": "clear educational explanation",
        "voice_preference_female": "en-AU-NatashaNeural",
        "personality": "Deliberate pacing, encouraging tones, excellent for e-learning platforms.",
        "avatar_rgb": [76, 175, 80]
    },
    {
        "id": "toon_boy",
        "name": "Toon Boy",
        "type": "Cartoon",
        "gender": "Male",
        "img_path": "characters/robot/base.png",
        "style": "fun, simple, enthusiastic",
        "voice_preference_male": "en-US-LiamNeural",
        "personality": "Animated voice tags, playful expressions, ideal for entertaining audiences.",
        "avatar_rgb": [214, 90, 49]
    }
]

def get_character_details(char_id: str) -> Dict[str, Any]:
    """Retrieves specific details for an active character by key."""
    for char in AVAILABLE_CHARACTERS:
        if char["id"] == char_id.lower().strip():
            return char
    # Return Maya as default
    return AVAILABLE_CHARACTERS[1]

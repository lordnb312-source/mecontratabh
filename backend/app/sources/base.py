from __future__ import annotations
from typing import Protocol

class JobAdapter(Protocol):
    name: str
    configured: bool
    def fetch(self, areas: list[str], city: str, radius_km: int) -> list[dict]: ...

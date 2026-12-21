from pathlib import Path

from pydantic_settings import BaseSettings, SettingsConfigDict

ROOT = Path(__file__).resolve().parent


class Settings(BaseSettings):
    model_config = SettingsConfigDict(env_file=ROOT / ".env", env_file_encoding="utf-8")

    app_name: str = "StageLink AI"
    app_host: str = "127.0.0.1"
    app_port: int = 8000
    spring_base_url: str = "http://localhost:8080"
    ollama_base_url: str = "http://127.0.0.1:11434"
    ollama_model: str = "qwen3.5:2b"
    ollama_timeout: float = 120
    ollama_num_ctx: int = 2048
    ollama_num_predict: int = 256
    ollama_num_thread: int = 2
    ollama_keep_alive: str = "2m"
    ai_temperature: float = 0.2
    recommend_limit: int = 5


settings = Settings()

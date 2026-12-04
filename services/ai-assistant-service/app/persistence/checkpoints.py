from collections.abc import AsyncIterator
from contextlib import asynccontextmanager
from typing import Any
from uuid import UUID

from langchain_core.runnables import RunnableConfig
from langgraph.checkpoint.base import BaseCheckpointSaver
from langgraph.checkpoint.postgres.aio import AsyncPostgresSaver
from psycopg.rows import dict_row
from psycopg_pool import AsyncConnectionPool


def checkpoint_config(conversation_id: UUID) -> RunnableConfig:
    return {"configurable": {"thread_id": str(conversation_id)}}


@asynccontextmanager
async def postgres_checkpointer(
    database_url: str, *, setup: bool = True,
) -> AsyncIterator[BaseCheckpointSaver[Any]]:
    """Open the checkpointer; Kubernetes delegates schema setup to its migration Job."""
    async with AsyncConnectionPool(
        conninfo=database_url,
        kwargs={"autocommit": True, "prepare_threshold": 0, "row_factory": dict_row},
        check=AsyncConnectionPool.check_connection,
        min_size=0,
        max_size=5,
    ) as pool:
        saver = AsyncPostgresSaver(pool)
        if setup:
            await saver.setup()
        yield saver

from fastapi import APIRouter

from app.api.v1.endpoints import auth, catalog, collections, media, meta, profile, stylist, tryon, wardrobe, weather

api_router = APIRouter()
api_router.include_router(auth.router)
api_router.include_router(profile.router)
api_router.include_router(wardrobe.router)
api_router.include_router(catalog.router)
api_router.include_router(stylist.router)
api_router.include_router(tryon.router)
api_router.include_router(collections.router)
api_router.include_router(weather.router)
api_router.include_router(meta.router)
api_router.include_router(media.router)

// Luz do Reino: shader próprio do modpack Futsutsuka na Akujo. Escrito do zero para Iris. Licença MIT.
// Os valores entre colchetes aparecem no menu de opções.
#define SHADOWS
//#define SOFT_SHADOWS
#define WAVING
//#define REFLECTIONS
#define WET_GROUND
//#define ENTITY_SHADOWS
#ifdef ENTITY_SHADOWS
#endif
#define BLOCK_CLOUDS
#define CLOUD_STEPS 7 //[4 7 12]
#ifdef BLOCK_CLOUDS
#endif
#ifdef WET_GROUND
#endif
//#define SUN_RAYS
#define BLOOM
#define REGION_LIGHT
#define SEASON_GRADE
#define BRIGHTNESS 1.0 //[0.7 0.8 0.9 1.0 1.1 1.2 1.35 1.5]
#define NIGHT 1.0 //[0.5 0.75 1.0 1.4 1.8 2.4]
#define SATURATION 1.0 //[0.8 0.9 1.0 1.08 1.16 1.25]
#define BLOOM_FORCE 1.0 //[0.4 0.7 1.0 1.4 1.8]
#define WAVE_FORCE 1.0 //[0.5 1.0 1.5 2.0]
#define FOG_FORCE 1.0 //[0.0 0.5 1.0 1.5 2.0]

const int shadowMapResolution = 1024; //[512 768 1024 1536 2048 3072]
const float shadowDistance = 48.0; //[32.0 48.0 64.0 96.0 128.0 160.0]
const float shadowDistanceRenderMul = 1.0;
const float shadowIntervalSize = 2.0;
const bool shadowHardwareFiltering = true;
const float sunPathRotation = -28.0; //[-40.0 -28.0 -15.0 0.0 15.0 28.0 40.0]
const float ambientOcclusionLevel = 0.85;
/*
const int colortex0Format = R11F_G11F_B10F;
const int colortex1Format = RGBA8;
const int colortex4Format = RGBA16F;
*/
const bool colortex4Clear = false;
const vec4 colortex1ClearColor = vec4(0.0, 0.0, 0.0, 0.0);

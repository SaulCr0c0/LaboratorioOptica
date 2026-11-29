// ==========================================================
// LaboratorioOptica.cpp — Módulo principal del juego
// ==========================================================
#include "LaboratorioOptica.h"

DEFINE_LOG_CATEGORY_STATIC(LogLaboratorioOptica, Log, All);

void FLaboratorioOpticaModule::StartupModule()
{
	UE_LOG(LogLaboratorioOptica, Log, TEXT("Módulo LaboratorioOptica iniciado."));
}

void FLaboratorioOpticaModule::ShutdownModule()
{
	UE_LOG(LogLaboratorioOptica, Log, TEXT("Módulo LaboratorioOptica finalizado."));
}

IMPLEMENT_PRIMARY_GAME_MODULE(FLaboratorioOpticaModule, LaboratorioOptica, "LaboratorioOptica");

// ==========================================================
// LaboratorioOptica.h — Módulo principal del juego
// Laboratorio Virtual de Óptica Geométrica (Propuesta 5)
// ==========================================================
#pragma once

#include "CoreMinimal.h"
#include "Modules/ModuleManager.h"

/**
 * Módulo principal del proyecto.
 * Toda la lógica del motor de óptica geométrica vive en este módulo.
 */
class FLaboratorioOpticaModule : public IModuleInterface
{
public:
	virtual void StartupModule() override;
	virtual void ShutdownModule() override;
};

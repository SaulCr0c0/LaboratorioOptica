// Target de juego — Laboratorio Virtual de Óptica Geométrica
using UnrealBuildTool;
using System.Collections.Generic;

public class LaboratorioOpticaTarget : TargetRules
{
	public LaboratorioOpticaTarget(TargetInfo Target) : base(Target)
	{
		Type = TargetType.Game;
		DefaultBuildSettings = BuildSettingsVersion.Latest;
		IncludeOrderVersion = EngineIncludeOrderVersion.Latest;
		ExtraModuleNames.Add("LaboratorioOptica");
	}
}

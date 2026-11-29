// Target de editor — Laboratorio Virtual de Óptica Geométrica
using UnrealBuildTool;
using System.Collections.Generic;

public class LaboratorioOpticaEditorTarget : TargetRules
{
	public LaboratorioOpticaEditorTarget(TargetInfo Target) : base(Target)
	{
		Type = TargetType.Editor;
		DefaultBuildSettings = BuildSettingsVersion.Latest;
		IncludeOrderVersion = EngineIncludeOrderVersion.Latest;
		ExtraModuleNames.Add("LaboratorioOptica");
	}
}

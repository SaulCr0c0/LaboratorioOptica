// Reglas de compilación del módulo LaboratorioOptica.
// Módulos de Unreal que utilizamos:
//   Core, CoreUObject, Engine : tipos base, UObject y actores
//   UMG, Slate, SlateCore     : interfaz de usuario (diagrama 2D, paneles en español)
//   RenderCore, RHI           : sensor virtual H×W → textura dinámica
using UnrealBuildTool;

public class LaboratorioOptica : ModuleRules
{
	public LaboratorioOptica(ReadOnlyTargetRules Target) : base(Target)
	{
		PCHUsage = PCHUsageMode.UseExplicitOrSharedPCHs;

		PublicDependencyModuleNames.AddRange(new string[]
		{
			"Core",
			"CoreUObject",
			"Engine",
			"InputCore",
			"UMG",
			"RenderCore",
			"RHI"
		});

		PrivateDependencyModuleNames.AddRange(new string[]
		{
			"Slate",
			"SlateCore"
		});
	}
}

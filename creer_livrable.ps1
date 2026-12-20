# Crée le livrable de l'objectif 4 sur le Bureau : Groupe7_Projet_Web_Objectif4.zip
#
# Usage (PowerShell, depuis le dossier airport) :
#   powershell -ExecutionPolicy Bypass -File .\creer_livrable.ps1
#
# Exclus : node_modules, .angular, dist, target, .git, .vscode, .idea,
#          le sujet (Projet_WEB_OBJ4.md), le package-lock.json vide de la racine, ce script,
#          MOTS_DE_PASSE.txt et reinitialiser_mot_de_passe_postgres.ps1 (mots de passe locaux).
# Les chemins du zip utilisent "/" : le zip s'ouvre correctement sous Windows, macOS et Linux.

$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.IO.Compression
Add-Type -AssemblyName System.IO.Compression.FileSystem

$source = $PSScriptRoot
$nom = 'Groupe7_Projet_Web_Objectif4'
$zip = Join-Path ([Environment]::GetFolderPath('Desktop')) "$nom.zip"

$dossiersExclus = @('node_modules', '.angular', 'dist', 'target', '.git', '.vscode', '.idea')
# à la racine seulement ; les deux derniers contiennent des mots de passe locaux
$fichiersExclus = @('Projet_WEB_OBJ4.md', 'package-lock.json', 'creer_livrable.ps1',
                    'MOTS_DE_PASSE.txt', 'reinitialiser_mot_de_passe_postgres.ps1')

if (Test-Path $zip) { Remove-Item $zip -Confirm:$false }

$archive = [System.IO.Compression.ZipFile]::Open($zip, 'Create')
$nombre = 0
try {
    Get-ChildItem -Path $source -Recurse -File -Force | ForEach-Object {
        $relatif = $_.FullName.Substring($source.Length + 1)
        $parties = $relatif -split '[\\/]'
        $exclu = ($parties | Where-Object { $dossiersExclus -contains $_ }).Count -gt 0
        if ($parties.Count -eq 1 -and $fichiersExclus -contains $relatif) { $exclu = $true }
        if (-not $exclu) {
            $entree = "$nom/" + ($parties -join '/')
            [void][System.IO.Compression.ZipFileExtensions]::CreateEntryFromFile($archive, $_.FullName, $entree, 'Optimal')
            $nombre++
        }
    }
}
finally {
    $archive.Dispose()
}

$taille = [Math]::Round((Get-Item $zip).Length / 1KB, 1)
# Message sans accents : PowerShell 5.1 lit ce fichier en ANSI.
Write-Output "Livrable cree : $zip ($nombre fichiers, $taille Ko)"

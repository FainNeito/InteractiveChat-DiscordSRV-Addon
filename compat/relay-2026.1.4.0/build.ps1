#requires -Version 7.4
param(
    [Parameter(Mandatory)] [string] $Addon,
    [Parameter(Mandatory)] [string] $InteractiveChat,
    [Parameter(Mandatory)] [string] $Asm,
    [Parameter(Mandatory)] [string] $Output,
    [Parameter(Mandatory)] [string] $Spigot
)
$ErrorActionPreference = 'Stop'
$PSNativeCommandUseErrorActionPreference = $true
if ((Get-FileHash $InteractiveChat).Hash -notin @(
    '1ED2916D6580E3F234FAEDFD580A9B9837253EEA2A5FF34DF2CC9C78563AE097',
    '19E8778BB34676EB4E0FB80139C60B4042C67F4CAFAC08217CE1DACA88E39190'
)) { throw 'Expected InteractiveChat 2026.1.4.0 or its Enthusia build' }
if ((Get-FileHash $Asm).Hash -ne '6F3828A215C920059A5EFA2FB55C233D6C54EC5CADCA99CE1B1BDD10077C7DDD') {
    throw 'Expected ASM 9.9.1'
}
if ((Get-FileHash $Spigot).Hash -ne '62A1A08D8009DEBB403794FAFFB157793DCB7DBC71C94B580908E6046B651538') {
    throw 'Expected Spigot API 1.20.6 build 57'
}
if (Test-Path $Output) { throw 'Choose an unused output file' }
$root = Split-Path (Split-Path $PSScriptRoot)
$package = 'com/loohp/interactivechatdiscordsrvaddon/utils'
$work = Join-Path ([IO.Path]::GetTempPath()) ([guid]::NewGuid())
$classes = Join-Path $work 'classes'
$proof = Join-Path $work 'proof'
$candidate = Join-Path $work 'candidate.jar'
New-Item -ItemType Directory -Path $classes,$proof -Force | Out-Null
java -cp $Asm "$PSScriptRoot/PortRelay.java" $Addon $classes
javac --release 8 -cp $InteractiveChat -d $classes "$root/common/src/main/java/$package/DiscordItemNamePresentation.java"
$integration = 'com/loohp/interactivechatdiscordsrvaddon/integration'
$api = $InteractiveChat + [IO.Path]::PathSeparator + $Spigot
javac --release 8 -cp $api -d $classes "$root/common/src/main/java/$integration/StaffPublicVisibility.java" "$root/common/src/main/java/$integration/EnthusiaStaffDiscordHook.java" "$PSScriptRoot/PublicRoster.java"
Copy-Item -LiteralPath $Addon -Destination $candidate
jar uf $candidate -C $classes com
$cp = $candidate + [IO.Path]::PathSeparator + $InteractiveChat
javac --release 8 -cp $cp -d $proof "$root/common/src/test/java/$package/DiscordItemNamePresentationProof.java"
java -Xverify:all -cp ($proof + [IO.Path]::PathSeparator + $cp) com.loohp.interactivechatdiscordsrvaddon.utils.DiscordItemNamePresentationProof
$runtime = $cp + [IO.Path]::PathSeparator + $Spigot
javac --release 8 -cp $runtime -d $proof "$root/common/src/test/java/$integration/StaffPublicVisibilityProof.java" "$PSScriptRoot/RosterProof.java"
foreach ($test in 'StaffPublicVisibilityProof','RosterProof') {
    java -Xverify:all -cp ($proof + [IO.Path]::PathSeparator + $runtime) "com.loohp.interactivechatdiscordsrvaddon.integration.$test"
}
Copy-Item -LiteralPath $candidate -Destination $Output
Get-FileHash $Output

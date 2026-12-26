param(
    [Parameter(Mandatory=$true)][ValidateSet('9','10.1')][string]$Version,
    [Parameter(Mandatory=$true)][string]$TomcatHome
)
$ErrorActionPreference='Stop'
Add-Type -AssemblyName System.IO.Compression.FileSystem
$root=Split-Path $PSScriptRoot
$short=if($Version -eq '9'){'9'}else{'10'}
$api=Join-Path (Resolve-Path $TomcatHome).Path 'lib/servlet-api.jar'
if(!(Test-Path -LiteralPath $api)){throw 'Tomcat lib/servlet-api.jar not found'}
$javac=Join-Path $env:JAVA_HOME 'bin/javac.exe'
$jar=Join-Path $env:JAVA_HOME 'bin/jar.exe'
$stage=Join-Path $root ("target/export-"+[guid]::NewGuid())
$project=Join-Path $stage 'FutureDebate'
$dist=Join-Path $root "target/eclipse-$Version"
New-Item -ItemType Directory -Force $project,"$project/src",$dist | Out-Null
foreach($part in '.project','.classpath','.settings','sql','tools','SETUP.md','src/main','src/tomcat9','src/tomcat10'){
    Copy-Item -Recurse -Force -LiteralPath "$root/$part" -Destination "$project/$part"
}
& "$project/tools/Select-Tomcat.ps1" -Version $Version
[IO.Compression.ZipFile]::CreateFromDirectory($project,"$stage/FutureDebate.zip",[IO.Compression.CompressionLevel]::Optimal,$true)
Copy-Item "$stage/FutureDebate.zip" "$dist/FutureDebate-Tomcat$Version.zip" -Force
$web="$project/src/main/webapp"
$classes="$web/WEB-INF/classes"
New-Item -ItemType Directory -Force $classes | Out-Null
Copy-Item "$project/sql/*.sql" $classes
$files=Get-ChildItem "$project/src/main/java","$project/src/tomcat$short/java" -Recurse -Filter '*.java'
& $javac --release 11 -encoding UTF-8 -classpath "$api;$web/WEB-INF/lib/*" -d $classes $files.FullName
if($LASTEXITCODE){throw 'Java compilation failed'}
& $jar --create --file "$dist/future.war" -C $web .
if($LASTEXITCODE){throw 'WAR creation failed'}
Write-Output $dist

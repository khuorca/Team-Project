param([switch]$Demo,[switch]$NoBrowser,[int]$Port=18080,[string]$TomcatHome=$env:TOMCAT_HOME)
$ErrorActionPreference='Stop'
$root=Split-Path $PSScriptRoot
Set-Location $root
$data="$root/.local/site"
if($Demo){
    if(!$PSBoundParameters.ContainsKey('Port')){ $Port=18081 }
    if($Port -eq 18080){ throw 'Choose a separate port for the demo' }
    $data="$root/.local/demo"
    Write-Host 'Local demo only: admin / BookClub2026!'
}
if(!$TomcatHome){
    $TomcatHome=Get-ChildItem -Path $root,(Split-Path $root) -Directory |
        Where-Object Name -Match '^apache-tomcat-(10\.1|9\.0)\.' |
        Sort-Object Name | Select-Object -First 1 -ExpandProperty FullName
}
if(!$TomcatHome -or !(Test-Path "$TomcatHome/bin/bootstrap.jar")){throw 'Set TOMCAT_HOME to Apache Tomcat 9 or 10.1.'}
$tc=(Resolve-Path $TomcatHome).Path
$java='java.exe'
$javac='javac.exe'
if(Test-Path "$env:JAVA_HOME/bin/javac.exe"){
    $java="$env:JAVA_HOME/bin/java.exe"
    $javac="$env:JAVA_HOME/bin/javac.exe"
}
$version=& $java -cp "$tc/lib/catalina.jar" org.apache.catalina.util.ServerInfo
if($version -match 'Tomcat/10\.1\.'){ $adapter='tomcat10' }
elseif($version -match 'Tomcat/9\.0\.'){ $adapter='tomcat9' }
else{throw 'Expected Tomcat 9 or 10.1'}
$url="http://127.0.0.1:$Port/future/"
$probe=New-Object Net.Sockets.TcpClient
try{$probe.Connect('127.0.0.1',$Port);$busy=$true}catch{$busy=$false}finally{$probe.Dispose()}
if($busy){
    $client=New-Object Net.WebClient
    $client.Proxy=$null; $client.Encoding=[Text.Encoding]::UTF8
    if($null -eq ($client.DownloadString($url+'api') | ConvertFrom-Json).predictions){ throw "Port $Port is busy" }
    Write-Host "Already running: $url"
    if(!$NoBrowser){Start-Process $url}
    exit 0
}
$base="$root/target/local-$adapter-$Port"
$web="$root/src/main/webapp"
$classes="$base/classes"
foreach($dir in 'conf','logs','webapps','temp','work','classes'){New-Item -ItemType Directory -Force "$base/$dir" | Out-Null}
Get-ChildItem "$tc/conf" -File | Copy-Item -Destination "$base/conf" -Force
$src=Get-ChildItem 'src/main/java',"src/$adapter/java" -Filter '*.java' -Recurse
& $javac --release 11 -encoding UTF-8 -classpath "$tc/lib/servlet-api.jar;$web/WEB-INF/lib/*" -d $classes $src.FullName
if($LASTEXITCODE){throw 'Compilation failed'}
Copy-Item 'sql/*.sql' $classes -Force
if($Demo){ Copy-Item 'tools/demo-only.sql' $classes -Force }
$doc=[Security.SecurityElement]::Escape($web)
$bin=[Security.SecurityElement]::Escape($classes)
@"
<Server port="-1">
  <Service name="Catalina">
    <Connector address="127.0.0.1" port="$Port" protocol="HTTP/1.1"/>
    <Engine name="Catalina" defaultHost="localhost">
      <Host name="localhost" appBase="webapps" autoDeploy="false">
        <Context path="/future" docBase="$doc" sessionCookieName="FUTURE_$Port">
          <Resources><PreResources className="org.apache.catalina.webresources.DirResourceSet"
            base="$bin" webAppMount="/WEB-INF/classes" internalPath="/"/></Resources>
        </Context>
      </Host>
    </Engine>
  </Service>
</Server>
"@ | Set-Content "$base/conf/server.xml" -Encoding UTF8
$env:DB_URL=''
Write-Host "Local site: $url (Ctrl+C to stop)"
if(!$NoBrowser){
    $job=Start-Job -ArgumentList $url -ScriptBlock {
        param($site)
        $client=New-Object Net.WebClient
        $client.Proxy=$null; $client.Encoding=[Text.Encoding]::UTF8
        for($i=0;$i -lt 60;$i++){
            try{if($null -ne ($client.DownloadString($site+'api') | ConvertFrom-Json).predictions){Start-Process $site; return}}catch{}
            Start-Sleep 1
        }
    }
}
& $java "-Dcatalina.home=$tc" "-Dcatalina.base=$base" "-Djava.io.tmpdir=$base/temp" "-Dfuture.local=true" "-Dfuture.demo=$($Demo.IsPresent)" "-Dfuture.data=$data" -cp "$tc/bin/bootstrap.jar;$tc/bin/tomcat-juli.jar" org.apache.catalina.startup.Bootstrap start

param([Parameter(Mandatory=$true)][ValidateSet('9','10.1')][string]$Version)
$ErrorActionPreference='Stop'
$root=Split-Path $PSScriptRoot
$ten=$Version -eq '10.1'
$runtime=if($ten){'Apache Tomcat v10.1'}else{'Apache Tomcat v9.0'}
$source=if($ten){'src/tomcat10/java'}else{'src/tomcat9/java'}
$spec=if($ten){'6.0'}else{'4.0'}
$namespace=if($ten){'https://jakarta.ee/xml/ns/jakartaee'}else{'http://xmlns.jcp.org/xml/ns/javaee'}
foreach($name in '.classpath','.settings/org.eclipse.wst.common.component','.settings/org.eclipse.wst.common.project.facet.core.xml','src/main/webapp/WEB-INF/web.xml'){
    $file=Join-Path $root $name
    $xml=[IO.File]::ReadAllText($file)
    $xml=$xml -replace 'Apache Tomcat v(9\.0|10\.1)',$runtime -replace 'src/tomcat(9|10)/java',$source
    $xml=$xml -replace 'facet="jst.web" version="(4|6).0"',('facet="jst.web" version="'+$spec+'"')
    $xml=$xml -replace '<web-app xmlns="[^"]+" version="[^"]+">',('<web-app xmlns="'+$namespace+'" version="'+$spec+'">')
    [void][xml]$xml
    [IO.File]::WriteAllText($file,$xml,[Text.UTF8Encoding]::new($false))
}
Write-Host "Ready for $runtime"

; Instalador do Aurora Player (Inno Setup 6). Gerado por build-installer.ps1, que informa os valores abaixo.
#ifndef AppVersion
  #error Informe /DAppVersion, /DSourceDir e /DOutputDir
#endif

[Setup]
; O AppId não pode mudar: é o que permite atualizar uma instalação existente.
AppId={{B4E1D7A2-6C39-4F58-9A1B-3D2E8C7F5A90}
AppName=Aurora Player
AppVersion={#AppVersion}
AppVerName=Aurora Player {#AppVersion}
AppPublisher=Aurora Player
AppPublisherURL=https://github.com/emanuelalves5879-tech/AuroraPlayer
VersionInfoVersion={#AppVersion}
DefaultDirName={localappdata}\Programs\AuroraPlayer
DefaultGroupName=Aurora Player
DisableProgramGroupPage=yes
DisableWelcomePage=no
DisableDirPage=no
; Instala só para o usuário atual, sem pedir administrador.
PrivilegesRequired=lowest
ArchitecturesAllowed=x64compatible
ArchitecturesInstallIn64BitMode=x64compatible
MinVersion=10.0.22000
OutputDir={#OutputDir}
OutputBaseFilename=AuroraPlayer-Setup
SetupIconFile=..\..\composeApp\icon.ico
UninstallDisplayIcon={app}\AuroraPlayer.exe
UninstallDisplayName=Aurora Player
WizardStyle=modern
WizardImageFile=installer-side.bmp
WizardSmallImageFile=installer-small.bmp
Compression=lzma2/max
SolidCompression=yes
CloseApplications=yes

[Languages]
Name: "ptbr"; MessagesFile: "compiler:Languages\BrazilianPortuguese.isl"

[Messages]
WelcomeLabel1=Bem-vindo ao Aurora Player
WelcomeLabel2=Seu player de música e vídeo para Windows 11, com biblioteca, playlists e modo Streaming.%n%nTudo o que é necessário já está incluído: não é preciso instalar Java nem codecs.%n%nVersão [name/ver].

[Tasks]
Name: "desktopicon"; Description: "Criar um atalho na área de trabalho"; GroupDescription: "Atalhos:"

[InstallDelete]
; Na atualização, remove os arquivos do programa antigo para não acumular bibliotecas repetidas.
Type: filesandordirs; Name: "{app}\app"; Check: IsUpgrade
Type: filesandordirs; Name: "{app}\runtime"; Check: IsUpgrade

[Files]
Source: "{#SourceDir}\*"; DestDir: "{app}"; Flags: recursesubdirs createallsubdirs ignoreversion

[Icons]
Name: "{autoprograms}\Aurora Player"; Filename: "{app}\AuroraPlayer.exe"
Name: "{autodesktop}\Aurora Player"; Filename: "{app}\AuroraPlayer.exe"; Tasks: desktopicon

[Run]
Filename: "{app}\AuroraPlayer.exe"; Description: "Abrir o Aurora Player"; Flags: nowait postinstall skipifsilent

[Code]
function IsUpgrade: Boolean;
begin
  Result := FileExists(ExpandConstant('{app}\AuroraPlayer.exe'));
end;

// Os dados pessoais só são apagados se o usuário pedir. O padrão, também no modo silencioso, é manter.
procedure CurUninstallStepChanged(CurUninstallStep: TUninstallStep);
begin
  if CurUninstallStep <> usPostUninstall then exit;
  if SuppressibleMsgBox('Apagar também seus dados do Aurora Player?' + #13#10#13#10 +
    'Biblioteca, playlists, favoritos, histórico, configurações e capas.' + #13#10 +
    'Suas músicas e vídeos não são apagados.' + #13#10#13#10 +
    'Escolha "Não" para mantê-los para uma próxima instalação.',
    mbConfirmation, MB_YESNO or MB_DEFBUTTON2, IDNO) = IDYES then
    DelTree(ExpandConstant('{localappdata}\AuroraPlayer'), True, True, True);
end;

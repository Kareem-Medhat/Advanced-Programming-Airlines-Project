{
  description = "SkyLine Airline Reservation System (Java 21 / JavaFX 21 / Maven)";

  inputs = {
    nixpkgs.url = "github:NixOS/nixpkgs/efe6f071ede9d21c37462d2d6682d5e670099684";
  };

  outputs = { self, nixpkgs }:
    let
      system = "x86_64-linux";
      pkgs = nixpkgs.legacyPackages.${system};

      javafxLibs = with pkgs; [
        gtk3
        glib
        pango
        cairo
        gdk-pixbuf
        atk
        freetype
        fontconfig
        libGL
        stdenv.cc.cc.lib
        zlib
        libx11
        libxtst
        libxxf86vm
        libxext
        libxrender
        libxi
      ];
    in
    {
      devShells.${system}.default = pkgs.mkShellNoCC {
        packages = with pkgs; [
          jdk21
          maven
          xvfb-run
        ];

        LD_LIBRARY_PATH = pkgs.lib.makeLibraryPath javafxLibs;

        shellHook = ''
          export XDG_DATA_DIRS="${pkgs.gsettings-desktop-schemas}/share/gsettings-schemas/${pkgs.gsettings-desktop-schemas.name}:${pkgs.gtk3}/share/gsettings-schemas/${pkgs.gtk3.name}:$XDG_DATA_DIRS"
        '';
      };
    };
}

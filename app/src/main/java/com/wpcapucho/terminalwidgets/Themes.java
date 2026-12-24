package com.wpcapucho.terminalwidgets;

/** Mesmos temas do Terminal Launcher (cores copiadas do projeto). */
final class Themes {
    static final class Theme {
        final String name; final int bg, surface, line, fg, dim, accent, warn;
        Theme(String n,String bg,String s,String l,String fg,String d,String a,String w){
            name=n; this.bg=parse(bg); surface=parse(s); line=parse(l); this.fg=parse(fg);
            dim=parse(d); accent=parse(a); warn=parse(w); }
        private static int parse(String hex){ return (int)Long.parseLong(hex.substring(1),16) | 0xFF000000; }
    }

    static final Theme[] ALL = {
        new Theme("nord", "#2e3440", "#3b4252", "#4c566a", "#d8dee9", "#98a3b8", "#88c0d0", "#ebcb8b"),
        new Theme("dracula", "#282a36", "#303341", "#44475a", "#f8f8f2", "#9aa1c7", "#bd93f9", "#f1fa8c"),
        new Theme("gruvbox", "#282828", "#32302f", "#504945", "#ebdbb2", "#a89984", "#b8bb26", "#fabd2f"),
        new Theme("tokyo", "#1a1b26", "#20222f", "#2f334d", "#c0caf5", "#7e87b3", "#7aa2f7", "#e0af68"),
        new Theme("solarized", "#002b36", "#073642", "#1a4a57", "#a2b1b1", "#7f969b", "#2aa198", "#d0a000"),
        new Theme("matrix", "#050805", "#0b120b", "#16301a", "#8fdc8f", "#58a363", "#39ff6a", "#d7e15a"),
        new Theme("amber", "#14100a", "#1c1610", "#3a2d1a", "#f0b45a", "#ad8645", "#ffb000", "#ffd27a"),
        new Theme("rose", "#1d1619", "#261c21", "#3c2b32", "#f1dfe4", "#b0919d", "#f4a3bf", "#f2c38b"),
        new Theme("ocean", "#0b1620", "#101f2c", "#1d3446", "#cfe3f1", "#83a0b5", "#4cc9f0", "#ffd166"),
        new Theme("paper", "#fafaf8", "#ffffff", "#e1e0da", "#2b2b28", "#6a6a62", "#1f6f8b", "#94620f"),
        new Theme("catppuccin", "#1e1e2e", "#313244", "#45475a", "#cdd6f4", "#a6adc8", "#a6e3a1", "#f9e2af"),
        new Theme("onedark", "#282c34", "#2f333d", "#3e4451", "#abb2bf", "#828997", "#98c379", "#e5c07b"),
        new Theme("monokai", "#272822", "#2f3029", "#3e3f38", "#f8f8f2", "#a6a69a", "#a6e22e", "#e6db74"),
        new Theme("synthwave", "#1a1033", "#241447", "#37235f", "#f5e6ff", "#b39ddb", "#ff2e97", "#ffd319"),
        new Theme("forest", "#0f1f16", "#16291d", "#24402e", "#d7e8d0", "#8fae94", "#7fc97f", "#e3c878"),
        new Theme("sunset", "#241318", "#301a20", "#47262e", "#f7e3d3", "#c49a8a", "#ff9a56", "#ffd166"),
        new Theme("coffee", "#1d140e", "#281b12", "#3d2a1c", "#ecdcC8", "#b39a7d", "#d9a05b", "#e8c87a"),
        new Theme("ice", "#eef6fb", "#ffffff", "#d3e5f2", "#1d3446", "#5f7d94", "#0e7bb5", "#9a6a14"),
        new Theme("lavender", "#f4f0fa", "#ffffff", "#e0d5f2", "#33254d", "#77689a", "#7c4dff", "#9a6a14"),
        new Theme("mint", "#ecf8f1", "#ffffff", "#cdeadd", "#17382a", "#5d8471", "#0d9464", "#9a6a14"),
        new Theme("oled", "#000000", "#0a0f0a", "#1a2b1a", "#c8f7c5", "#6f9a6f", "#39ff6a", "#d7e15a"),
        new Theme("abismo", "#000000", "#050a14", "#12233d", "#cfe6ff", "#6f8fb5", "#38b6ff", "#ffd166"),
        new Theme("violeta", "#000000", "#0d0618", "#2a1650", "#e6dcff", "#9a86c8", "#b388ff", "#ffd166"),
        new Theme("neon", "#000000", "#12040f", "#38102e", "#ffe6f7", "#c07ba8", "#ff2e97", "#ffd319"),
        new Theme("brasa", "#000000", "#140a04", "#3d2110", "#ffe3c8", "#c08d63", "#ff8c42", "#ffd166"),
        new Theme("sangue", "#000000", "#140404", "#3d1010", "#ffd9d9", "#b57a7a", "#ff3b3b", "#ffb703"),
        new Theme("turquesa", "#000000", "#04120f", "#10332c", "#d2fff2", "#6fae9f", "#2ee6a8", "#f9e2af"),
        new Theme("ouro", "#000000", "#121004", "#38300f", "#fff3c4", "#b8a86a", "#ffd700", "#ffb703"),
        new Theme("mono", "#000000", "#0a0a0a", "#262626", "#f5f5f5", "#9a9a9a", "#ffffff", "#d6d6d6"),
        new Theme("lima", "#000000", "#0c1204", "#26380f", "#efffC8", "#9db56a", "#c6ff00", "#ffee58"),
    };

    static Theme byName(String name) {
        for (Theme t : ALL) if (t.name.equals(name)) return t;
        return ALL[5]; // matrix, padrão
    }
}

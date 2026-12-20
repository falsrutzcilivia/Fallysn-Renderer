package com.fallysn.renderer.compat;

import com.fallysn.renderer.gui.FallysnRendererScreen;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

public class FallysnModMenuIntegration implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return FallysnRendererScreen::new;
    }
}

package com.example.buttermod.client;

import com.example.buttermod.ButterMod;
import com.example.buttermod.client.model.CreamyCoyoteModel;
import com.example.buttermod.entity.CreamyCoyoteEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class CreamyCoyoteRenderer extends MobRenderer<CreamyCoyoteEntity, CreamyCoyoteModel> {
    private static final ResourceLocation TEXTURE = ButterMod.id("textures/entity/creamy_coyote.png");

    public CreamyCoyoteRenderer(EntityRendererProvider.Context context) {
        super(context, new CreamyCoyoteModel(context.bakeLayer(CreamyCoyoteModel.LAYER_LOCATION)), 0.45F);
    }

    @Override
    public ResourceLocation getTextureLocation(CreamyCoyoteEntity entity) {
        return TEXTURE;
    }
}
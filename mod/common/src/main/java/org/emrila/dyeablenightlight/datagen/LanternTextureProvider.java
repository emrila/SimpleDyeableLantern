/**
 *
 */
package org.emrila.dyeablenightlight.datagen;

import com.google.common.hash.Hashing;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.world.item.DyeColor;
import org.emrila.dyeablenightlight.ModConstants;
import org.emrila.dyeablenightlight.ModUtil;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.concurrent.CompletableFuture;

public class LanternTextureProvider implements DataProvider {
    private static final String TOP_PATH = "block/dyeable_night_light_top";
    private static final String SOURCE = "/assets/" + ModConstants.MOD_ID + "/textures/" + TOP_PATH + ".png";
    private static final String SOURCE_MCMETA = SOURCE + ".mcmeta";

    private static final String ITEM_PATH = "item/dyeable_night_light";
    private static final String ITEM_SOURCE  = "/assets/" + ModConstants.MOD_ID + "/textures/" + ITEM_PATH + ".png";

    private final PackOutput.PathProvider textures;

    public LanternTextureProvider(PackOutput output) {
        textures = output.createPathProvider(PackOutput.Target.RESOURCE_PACK, "textures");
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        try (InputStream input = LanternTextureProvider.class.getResourceAsStream(SOURCE);
             InputStream meta = LanternTextureProvider.class.getResourceAsStream(SOURCE_MCMETA);
             InputStream item = LanternTextureProvider.class.getResourceAsStream(ITEM_SOURCE)) {

            if (input == null) {
                throw new IOException("Missing lantern texture " + SOURCE);
            }

            BufferedImage base = ImageIO.read(input);
            if (base == null) {
                throw new IOException("Could not decode lantern texture " + SOURCE);
            }

            byte[] mcmeta = meta == null ? new byte[0] : meta.readAllBytes();

            BufferedImage itemImage = item == null ? null : ImageIO.read(item);

            for (DyeColor dye : DyeColor.values()) {
                byte[] png = bakeTexture(base, dye.getTextureDiffuseColor());
                Identifier topTextureId = topTexture(dye);

                cache.writeIfNeeded(textures.file(topTextureId, "png"), png, Hashing.sha1().hashBytes(png));
                cache.writeIfNeeded(textures.file(topTextureId.withSuffix("_e"), "png"), png, Hashing.sha1().hashBytes(png));

                if (mcmeta.length > 0) {
                    cache.writeIfNeeded(textures.file(topTextureId, "png.mcmeta"), mcmeta, Hashing.sha1().hashBytes(mcmeta));
                    cache.writeIfNeeded(textures.file(topTextureId.withSuffix("_e"), "png.mcmeta"), mcmeta, Hashing.sha1().hashBytes(mcmeta));
                }

                if(itemImage != null) {
                    byte[] itemPng = bakeTexture(itemImage, dye.getTextureDiffuseColor(), 12);
                    cache.writeIfNeeded(textures.file(itemTexture(dye), "png"), itemPng, Hashing.sha1().hashBytes(itemPng));
                }
            }

            return CompletableFuture.completedFuture(null);
        } catch (IOException e) {
            return CompletableFuture.failedFuture(e);
        }
    }

    private static byte[] bakeTexture(BufferedImage base, int dye) throws IOException {
        int width = base.getWidth();
        int height = base.getHeight();
        int[] pixels = base.getRGB(0, 0, width, height, null, 0, width);

        int opaqueWhite = ARGB.white(255);
        float maxWeightBrightness = 180f;
        float whiteBrightness = 255f;
        float maxDyeWeight = 0.95f;
        float whiteDyeWeight = maxDyeWeight * (2f / 3f);

        float brightnessRange = whiteBrightness - maxWeightBrightness;
        float dyeWeightDelta = whiteDyeWeight - maxDyeWeight;

        for (int i = 0; i < pixels.length; i++) {
            int pixel = pixels[i];
            int brightness = ARGB.red(ARGB.greyscale(pixel));

            float brightnessFraction = Math.clamp((brightness - maxWeightBrightness) / brightnessRange, 0f, 1f);
            float weight = maxDyeWeight + brightnessFraction * dyeWeightDelta;

            int tint = ARGB.srgbLerp(weight, opaqueWhite, dye);
            pixels[i] = ARGB.multiply(pixel, tint);
        }

        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        image.setRGB(0, 0, width, height, pixels, 0, width);

        ByteArrayOutputStream png = new ByteArrayOutputStream();
        ImageIO.write(image, "png", png);
        return png.toByteArray();
    }

    private static byte[] bakeTexture(BufferedImage base, int dye, int breakAtRow) throws IOException {
        int width = base.getWidth();
        int height = base.getHeight();
        int[] pixels = base.getRGB(0, 0, width, height, null, 0, width);

        int opaqueWhite = ARGB.white(255);
        float maxWeightBrightness = 180f;
        float whiteBrightness = 255f;
        float maxDyeWeight = 0.95f;
        float whiteDyeWeight = maxDyeWeight * (2f / 3f);

        float brightnessRange = whiteBrightness - maxWeightBrightness;
        float dyeWeightDelta = whiteDyeWeight - maxDyeWeight;

        for (int i = 0; i < pixels.length; i++) {
            if(i / width == breakAtRow) break;

            int pixel = pixels[i];
            int brightness = ARGB.red(ARGB.greyscale(pixel));

            float brightnessFraction = Math.clamp((brightness - maxWeightBrightness) / brightnessRange, 0f, 1f);
            float weight = maxDyeWeight + brightnessFraction * dyeWeightDelta;

            int tint = ARGB.srgbLerp(weight, opaqueWhite, dye);
            pixels[i] = ARGB.multiply(pixel, tint);
        }

        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        image.setRGB(0, 0, width, height, pixels, 0, width);

        ByteArrayOutputStream png = new ByteArrayOutputStream();
        ImageIO.write(image, "png", png);
        return png.toByteArray();
    }

    static Identifier topTexture(DyeColor dye) {
        return ModUtil.id(dye).withPrefix("block/");
    }

    static Identifier itemTexture(DyeColor dye) {
        return ModUtil.id(dye).withPrefix("item/");
    }

    @Override
    public String getName() {
        return "Dyeable lantern textures";
    }
}

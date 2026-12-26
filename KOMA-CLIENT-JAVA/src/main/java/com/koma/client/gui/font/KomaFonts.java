package com.koma.client.gui.font;

import net.minecraft.util.ResourceLocation;

/**
 * Lazy font bank providing Outfit / DM Sans / JetBrains Mono for Latin
 * plus Vazirmatn (Bold / Medium / Regular) with automatic Persian RTL routing.
 */
public final class KomaFonts {
    private static KomaFontRenderer title;
    private static KomaFontRenderer heading;
    private static KomaFontRenderer body;
    private static KomaFontRenderer small;
    private static KomaFontRenderer mono;

    private static KomaFontRenderer faTitle;
    private static KomaFontRenderer faHeading;
    private static KomaFontRenderer faBody;
    private static KomaFontRenderer faSmall;

    private KomaFonts() {}

    public static KomaFontRenderer faTitle() {
        if (faTitle == null) {
            faTitle = new KomaFontRenderer(new ResourceLocation("komaclient", "fonts/Vazirmatn-Bold.ttf"), 18.0f, true);
        }
        return faTitle;
    }

    public static KomaFontRenderer faHeading() {
        if (faHeading == null) {
            faHeading = new KomaFontRenderer(new ResourceLocation("komaclient", "fonts/Vazirmatn-Bold.ttf"), 12.0f, true);
        }
        return faHeading;
    }

    public static KomaFontRenderer faBody() {
        if (faBody == null) {
            faBody = new KomaFontRenderer(new ResourceLocation("komaclient", "fonts/Vazirmatn-Medium.ttf"), 9.5f, true);
        }
        return faBody;
    }

    public static KomaFontRenderer faSmall() {
        if (faSmall == null) {
            faSmall = new KomaFontRenderer(new ResourceLocation("komaclient", "fonts/Vazirmatn-Regular.ttf"), 8.5f, true);
        }
        return faSmall;
    }

    public static KomaFontRenderer title() {
        if (title == null) {
            title = new KomaFontRenderer(new ResourceLocation("komaclient", "fonts/Outfit-Bold.ttf"), 20.0f);
            title.setPersianFallback(faTitle());
        }
        return title;
    }

    public static KomaFontRenderer heading() {
        if (heading == null) {
            heading = new KomaFontRenderer(new ResourceLocation("komaclient", "fonts/Outfit-SemiBold.ttf"), 13.0f);
            heading.setPersianFallback(faHeading());
        }
        return heading;
    }

    public static KomaFontRenderer body() {
        if (body == null) {
            body = new KomaFontRenderer(new ResourceLocation("komaclient", "fonts/DMSans-Medium.ttf"), 10.0f);
            body.setPersianFallback(faBody());
        }
        return body;
    }

    public static KomaFontRenderer small() {
        if (small == null) {
            small = new KomaFontRenderer(new ResourceLocation("komaclient", "fonts/DMSans-Regular.ttf"), 8.5f);
            small.setPersianFallback(faSmall());
        }
        return small;
    }

    public static KomaFontRenderer mono() {
        if (mono == null) {
            mono = new KomaFontRenderer(new ResourceLocation("komaclient", "fonts/JetBrainsMono-Medium.ttf"), 9.0f);
            mono.setPersianFallback(faSmall());
        }
        return mono;
    }

    public static void warmup() {
        title();
        heading();
        body();
        small();
        mono();
    }
}

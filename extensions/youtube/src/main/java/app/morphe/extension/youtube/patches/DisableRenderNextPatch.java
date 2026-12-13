/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5799
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to Morphe contributions.
 */

package app.morphe.extension.youtube.patches;

import androidx.annotation.Nullable;

import com.google.protobuf.MessageLite;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.patches.components.ByteArrayFilterGroup;

@SuppressWarnings("unused")
public final class DisableRenderNextPatch {

    /**
     * Protobuf keys of every extension that leads Litho to resolve CSS classes natively.
     * The conversion resolves CSS classes only with the id of a stylesheet,
     * and the id comes only from these extensions:
     * <ul>
     *   <li>StyleSheet (484616221) of the element properties, the stylesheet of the element and its children.</li>
     *   <li>The stylesheet (172034226) of the component properties, the stylesheet of a component
     *       the app materializes from its template: the CSS classes are in the template, not in the element.</li>
     *   <li>ClassProperties (503223997) of the element properties, the CSS classes of the element,
     *       resolved with the stylesheet of a parent element.</li>
     * </ul>
     */
    private static final ByteArrayFilterGroup CSS = new ByteArrayFilterGroup(
            null,
            new byte[]{(byte) 0xEA, (byte) 0x81, (byte) 0xD5, (byte) 0xB8, 0x0E},
            new byte[]{(byte) 0x92, (byte) 0x8B, (byte) 0xA1, (byte) 0x90, 0x05},
            new byte[]{(byte) 0xEA, (byte) 0xEB, (byte) 0xD2, (byte) 0xFF, 0x0E}
    );

    private static final byte[] EMPTY_ELEMENT = new byte[0];

    /**
     * Litho cannot style the elements styled with CSS: resolving their CSS classes throws an exception,
     * such as "Align items must have an identifier value", or crashes the app natively.
     * The stock app presents them with RenderNext, when the server enables it for the element.
     */
    private static boolean isStyledWithCss(byte[] element) {
        return CSS.check(element).isFiltered();
    }

    /**
     * Injection point.
     *
     * @return The element, if it's styled with CSS, so the RenderNext enablement check reads it.
     *         Otherwise an empty element, so the element is not RenderNext and is presented with Litho.
     */
    @Nullable
    public static byte[] getRenderNextCheckElement(@Nullable byte[] element) {
        if (element == null) {
            return null;
        }

        if (isStyledWithCss(element)) {
            Logger.printDebug(() -> "Element styled with CSS, RenderNext enablement check is kept");
            return element;
        }

        return EMPTY_ELEMENT;
    }

    /**
     * Injection point.
     *
     * @param renderNext The RenderNext field of the element config.
     * @param element    The element with its config.
     * @return The field, if the element is styled with CSS. Otherwise false, so the element is presented with Litho.
     */
    public static boolean isRenderNextConfigEnabled(boolean renderNext, Object element) {
        if (!renderNext) {
            return false;
        }

        try {
            if (element instanceof MessageLite message && isStyledWithCss(message.toByteArray())) {
                Logger.printDebug(() -> "Element styled with CSS, RenderNext config field is kept");
                return true;
            }
        } catch (Exception ex) {
            Logger.printException(() -> "isRenderNextConfigEnabled failure", ex);
        }

        return false;
    }
}

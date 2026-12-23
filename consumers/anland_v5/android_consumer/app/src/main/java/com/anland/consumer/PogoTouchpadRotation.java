package com.anland.consumer;

import android.graphics.Matrix;
import android.view.InputDevice;
import android.view.MotionEvent;

/**
 * Compensates for portrait-native hardware touchpads (such as Samsung Galaxy
 * Tab Book Cover Keyboard's {@code sec_touchpad_pogo}, which reports raw ABS_X
 * along the short vertical edge bottom-to-top and ABS_Y along the long
 * horizontal edge left-to-right).
 *
 * <p>In normal Android mode Samsung's InputReader applies an OEM quirk to
 * rotate gestures, but both Pointer Capture ({@code CapturedTouchpadEventConverter})
 * and Immersive Mode ({@code libinputgrab.so}) receive the raw portrait-frame
 * coordinates directly. Rotating 90° clockwise ({@code x' = rawY},
 * {@code y' = (minX + maxX) - rawX}) and swapping X/Y input ranges restores
 * cursor direction, aspect-ratio scaling, two-finger scrolling, and clickpad
 * button zones.
 */
final class PogoTouchpadRotation {
    static final String SAMSUNG_POGO_TOUCHPAD_NAME = "sec_touchpad_pogo";

    private PogoTouchpadRotation() {}

    static boolean shouldRotateCapturedPad(String deviceName,
                                           float rangeX, float rangeY) {
        return SAMSUNG_POGO_TOUCHPAD_NAME.equals(deviceName)
                && rangeX > 0f && rangeX < rangeY;
    }

    static boolean shouldRotateGrabbedPad(int minX, int maxX,
                                          int minY, int maxY) {
        int rangeX = maxX - minX;
        int rangeY = maxY - minY;
        return rangeX > 0 && rangeY > 0 && rangeX < rangeY;
    }

    static float[] rotationMatrixValues(float minX, float maxX) {
        return new float[] {
                0f,  1f, 0f,
               -1f,  0f, minX + maxX,
                0f,  0f, 1f
        };
    }

    static void mapGrabbedPadContact(int minX, int maxX, int minY, int maxY,
                                     float rawX, float rawY, float[] out) {
        if (shouldRotateGrabbedPad(minX, maxX, minY, maxY)) {
            out[0] = rawY;
            out[1] = (minX + maxX) - rawX;
        } else {
            out[0] = rawX;
            out[1] = rawY;
        }
    }

    static int remapAxis(boolean rotated, int axis) {
        if (!rotated)
            return axis;
        if (axis == MotionEvent.AXIS_X)
            return MotionEvent.AXIS_Y;
        if (axis == MotionEvent.AXIS_Y)
            return MotionEvent.AXIS_X;
        return axis;
    }

    static InputDevice.MotionRange touchpadRange(InputDevice device, int axis) {
        if (device == null)
            return null;
        InputDevice.MotionRange range = device.getMotionRange(
                axis, InputDevice.SOURCE_TOUCHPAD);
        return range != null ? range : device.getMotionRange(axis);
    }

    static boolean isRotatedCapturedPad(MotionEvent event) {
        if (event == null)
            return false;
        InputDevice device = event.getDevice();
        if (device == null)
            return false;
        InputDevice.MotionRange xRange = touchpadRange(device, MotionEvent.AXIS_X);
        InputDevice.MotionRange yRange = touchpadRange(device, MotionEvent.AXIS_Y);
        if (xRange == null || yRange == null)
            return false;
        return shouldRotateCapturedPad(device.getName(),
                xRange.getRange(), yRange.getRange());
    }

    /**
     * Returns a 90° CW rotated copy of {@code event} when it originates from a
     * portrait-frame {@code sec_touchpad_pogo}, or {@code event} unchanged
     * otherwise. Callers must {@link MotionEvent#recycle()} the returned event
     * when it differs from {@code event}.
     *
     * <p>The copy intentionally keeps {@link InputDevice#SOURCE_TOUCHSCREEN}
     * rather than restoring {@link InputDevice#SOURCE_TOUCHPAD}: on Android 14+
     * {@code MotionEvent.getX()/getY()} ignores the transform matrix for
     * {@code SOURCE_CLASS_POSITION} events.
     */
    static MotionEvent rotateCapturedEventIfNeeded(MotionEvent event) {
        if (!isRotatedCapturedPad(event))
            return event;
        InputDevice.MotionRange xRange = touchpadRange(
                event.getDevice(), MotionEvent.AXIS_X);
        if (xRange == null)
            return event;

        MotionEvent copy = MotionEvent.obtain(event);
        copy.setSource(InputDevice.SOURCE_TOUCHSCREEN);
        Matrix matrix = new Matrix();
        matrix.setValues(rotationMatrixValues(xRange.getMin(), xRange.getMax()));
        copy.transform(matrix);
        return copy;
    }

    static void setCapturedInputBounds(Touchpad pad, MotionEvent event,
                                       InputDevice.MotionRange xRange,
                                       InputDevice.MotionRange yRange) {
        if (isRotatedCapturedPad(event)) {
            pad.setInputBounds(yRange.getMin(), xRange.getMin(),
                    yRange.getRange(), xRange.getRange());
        } else {
            pad.setInputBounds(xRange.getMin(), yRange.getMin(),
                    xRange.getRange(), yRange.getRange());
        }
    }

    static void setGrabbedInputBounds(Touchpad pad, int minX, int maxX,
                                      int minY, int maxY) {
        int rangeX = maxX - minX;
        int rangeY = maxY - minY;
        if (shouldRotateGrabbedPad(minX, maxX, minY, maxY)) {
            pad.setInputBounds(minY, minX, rangeY, rangeX);
        } else {
            pad.setInputBounds(minX, minY, rangeX, rangeY);
        }
    }
}

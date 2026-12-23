package com.anland.consumer;

import android.view.InputDevice;
import android.view.MotionEvent;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class SamsungMultiControlMouseTest {
    @Test
    public void acceptsSamsungMultiControlVirtualMouse() {
        int multiControlSource = InputDevice.SOURCE_MOUSE | InputDevice.SOURCE_TOUCHSCREEN; // 0x3002
        assertTrue(MainActivity.isMouseSourceAndTool(multiControlSource, MotionEvent.TOOL_TYPE_MOUSE));
    }

    @Test
    public void rejectsRealTouchscreenFingerAndStylus() {
        assertFalse(MainActivity.isMouseSourceAndTool(
                InputDevice.SOURCE_TOUCHSCREEN, MotionEvent.TOOL_TYPE_FINGER));
        assertFalse(MainActivity.isMouseSourceAndTool(
                InputDevice.SOURCE_MOUSE | InputDevice.SOURCE_TOUCHSCREEN, MotionEvent.TOOL_TYPE_FINGER));
        assertFalse(MainActivity.isMouseSourceAndTool(
                InputDevice.SOURCE_MOUSE | InputDevice.SOURCE_TOUCHSCREEN, MotionEvent.TOOL_TYPE_STYLUS));
        assertFalse(MainActivity.isMouseSourceAndTool(
                InputDevice.SOURCE_MOUSE, MotionEvent.TOOL_TYPE_STYLUS));
        assertFalse(MainActivity.isMouseSourceAndTool(
                InputDevice.SOURCE_MOUSE, MotionEvent.TOOL_TYPE_ERASER));
    }

    @Test
    public void acceptsStandardMouseAndTouchpad() {
        assertTrue(MainActivity.isMouseSourceAndTool(
                InputDevice.SOURCE_MOUSE, MotionEvent.TOOL_TYPE_MOUSE));
        assertTrue(MainActivity.isMouseSourceAndTool(
                InputDevice.SOURCE_MOUSE, MotionEvent.TOOL_TYPE_FINGER));
        assertTrue(MainActivity.isMouseSourceAndTool(
                InputDevice.SOURCE_MOUSE, MotionEvent.TOOL_TYPE_UNKNOWN));
    }
}

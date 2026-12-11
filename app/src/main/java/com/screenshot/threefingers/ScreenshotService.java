package com.screenshot.threefingers;
import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.AccessibilityGestureEvent;
import android.view.accessibility.AccessibilityEvent;
public class ScreenshotService extends AccessibilityService {
 @Override public boolean onGesture(AccessibilityGestureEvent event) {
  if(event.getGestureId()==GESTURE_3_FINGER_SWIPE_DOWN) return performGlobalAction(GLOBAL_ACTION_TAKE_SCREENSHOT);
  return super.onGesture(event);
 }
 @Override public void onAccessibilityEvent(AccessibilityEvent event) {}
 @Override public void onInterrupt() {}
}
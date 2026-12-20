 // Modified for Yamikaze
package com.waenhancer.hooking;

import android.app.Activity;
import androidx.annotation.NonNull;

/**
 * Optional lifecycle contract for lazy hooks that bind state to a specific screen Activity.
 */
public interface ScreenScopedFeature {
    void onScreenDisposed(@NonNull Activity activity);
}

package com.studypulse.app.presentation.challenge;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.studypulse.app.R;

/** Small helper so every Battle screen opens the next one the same way. */
public final class BattleNav {

    /** Back stack name of the first Ranked screen; popping it inclusive returns to Battle. */
    public static final String RANKED_FLOW = "ranked_flow";

    private BattleNav() {
    }

    public static void open(Fragment from, Fragment target, String backStackName) {
        // Uses the same container id and manager that BattleFragment already used.
        from.getParentFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, target)
                .addToBackStack(backStackName)
                .commit();
    }

    /** Leaves Finding / Found / Quiz / Result in one step and returns to the Battle screen. */
    public static void leaveRankedFlow(Fragment from) {
        from.getParentFragmentManager()
                .popBackStack(RANKED_FLOW, FragmentManager.POP_BACK_STACK_INCLUSIVE);
    }
}

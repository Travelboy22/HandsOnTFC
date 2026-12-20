package dev.travelboy.handson_tfc.station;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.dries007.tfc.common.capabilities.forge.ForgeRule;
import net.dries007.tfc.common.capabilities.forge.ForgeStep;

/**
 * Finds TFC forging steps that take a piece from its present work to the plan's target and end the way the plan's rules ask.
 * The hammer anvil applies them one blow at a time, so the player only ever hammers: the draws, bends and punches TFC needs
 * happen behind the scenes. It searches the work together with the last three steps (the ones TFC's rules look at), so steps
 * already struck count toward the rules, and asking again after every blow carries on the same way. Work must stay inside TFC's
 * range (0 to {@link ForgeStep#LIMIT}, exclusive) at every step, or TFC ruins the piece.
 */
public final class ForgePlanner {
    /** Steps by index, with one more index for "no step yet" (history shorter than three). */
    private static final int NONE = ForgeStep.VALUES.length;
    private static final int KINDS = NONE + 1;

    private ForgePlanner() {
    }

    /**
     * The shortest list of steps from {@code work} (with {@code lastSteps}, oldest first, as TFC keeps them) to {@code target}
     * whose ending meets every rule; empty when the piece is already done, null when there is no way.
     */
    public static List<ForgeStep> plan(int work, int target, List<ForgeRule> rules, List<ForgeStep> lastSteps) {
        if (!inRange(work) || !inRange(target)) {
            return null;
        }
        int n = lastSteps.size();
        int l1 = n > 0 ? lastSteps.get(n - 1).ordinal() : NONE;
        int l2 = n > 1 ? lastSteps.get(n - 2).ordinal() : NONE;
        int l3 = n > 2 ? lastSteps.get(n - 3).ordinal() : NONE;
        int start = key(work, l1, l2, l3);
        int states = ForgeStep.LIMIT * KINDS * KINDS * KINDS;
        int[] prev = new int[states];
        boolean[] seen = new boolean[states];
        ArrayDeque<Integer> queue = new ArrayDeque<>();
        queue.add(start);
        seen[start] = true;
        while (!queue.isEmpty()) {
            int state = queue.poll();
            int w = state / (KINDS * KINDS * KINDS);
            int a = state / (KINDS * KINDS) % KINDS;
            int b = state / KINDS % KINDS;
            if (w == target && meets(rules, a, b, state % KINDS)) {
                List<ForgeStep> steps = new ArrayList<>();
                for (int s = state; s != start; s = prev[s]) {
                    steps.add(ForgeStep.VALUES[s / (KINDS * KINDS) % KINDS]);
                }
                Collections.reverse(steps);
                return steps;
            }
            for (ForgeStep step : ForgeStep.VALUES) {
                int next = w + step.step();
                if (!inRange(next)) {
                    continue;
                }
                int to = key(next, step.ordinal(), a, b);
                if (!seen[to]) {
                    seen[to] = true;
                    prev[to] = state;
                    queue.add(to);
                }
            }
        }
        return null;
    }

    private static int key(int work, int last, int second, int third) {
        return ((work * KINDS + last) * KINDS + second) * KINDS + third;
    }

    private static boolean meets(List<ForgeRule> rules, int last, int second, int third) {
        ForgeStep l = last == NONE ? null : ForgeStep.VALUES[last];
        ForgeStep s = second == NONE ? null : ForgeStep.VALUES[second];
        ForgeStep t = third == NONE ? null : ForgeStep.VALUES[third];
        // TFC 3 checks a rule against its step history: build one, oldest step first.
        net.dries007.tfc.common.capabilities.forge.ForgeSteps steps = new net.dries007.tfc.common.capabilities.forge.ForgeSteps();
        for (ForgeStep step : new ForgeStep[] {t, s, l}) {
            if (step != null) {
                steps.addStep(step);
            }
        }
        for (ForgeRule rule : rules) {
            if (!rule.matches(steps)) {
                return false;
            }
        }
        return true;
    }

    private static boolean inRange(int work) {
        return work >= 0 && work < ForgeStep.LIMIT;
    }

    /** The blow the player is asked for, for a TFC step: 1 light, 2 medium, 3 heavy, by how far the step moves the work. */
    public static int strengthOf(ForgeStep step) {
        int size = Math.abs(step.step());
        return size <= 3 ? 1 : size <= 7 ? 2 : 3;
    }
}

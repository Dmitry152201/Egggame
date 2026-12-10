package com.egggame.command;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TutorialTextTest {

    @Test
    void welcomeText_doesNotShowSlashCommands() {
        assertFalse(TutorialText.getWelcomeText().contains("/"));
    }

    @Test
    void helpText_isTheOnlyCommandReference() {
        assertTrue(TutorialText.getHelpText().contains("/fight"));
        assertTrue(TutorialText.getHelpText().contains("/menu"));
    }
}

package com.revature.apiTests;

import com.revature.planetarium.utility.test.Utility;
import org.junit.jupiter.api.BeforeEach;

public class APISuite {
    // Resetting the database
    @BeforeEach
    public void resetDB() throws Exception {
        Utility.resetTestDatabase();
    }
}

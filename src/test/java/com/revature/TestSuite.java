package com.revature;


import com.revature.repositoryTests.*;
import com.revature.apiTests.*;
import com.revature.serviceTests.*;

import com.revature.systemTests.TestRunner;
import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

@Suite
@SelectClasses({
        UserRepoTests.class,
        MoonRepoTests.class,
        PlanetRepoTests.class,

        UserServiceTests.class,
        MoonServiceTests.class,
        PlanetServiceTests.class,

        UserAPITests.class,
        MoonAPITests.class,
        PlanetAPITests.class,

        TestRunner.class
})
public class TestSuite {
}
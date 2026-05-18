package AutoMationTestClasses;

import org.testng.annotations.DataProvider;

public class TestData {

    @DataProvider(name = "accounts")
    public static Object[][] accounts() {
        return new Object[][]{
                {"standard_user", "secret_sauce"},
                {"problem_user", "secret_sauce"},
                {"performance_glitch_user", "secret_sauce"},
                {"error_user", "secret_sauce"},
                {"visual_user", "secret_sauce"}
        };
    }
}

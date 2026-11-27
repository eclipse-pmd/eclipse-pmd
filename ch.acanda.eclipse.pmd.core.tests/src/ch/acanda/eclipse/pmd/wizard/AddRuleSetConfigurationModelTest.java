package ch.acanda.eclipse.pmd.wizard;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.function.Supplier;

import org.eclipse.core.resources.IProject;
import org.eclipse.core.resources.IWorkspace;
import org.eclipse.core.resources.IWorkspaceRoot;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import ch.acanda.eclipse.pmd.ui.model.ValidationResult;

/**
 * Tests the PMD rule set functionality of the PMD property dialog.
 */
public class AddRuleSetConfigurationModelTest {

    /**
     * Verifies that a rule set configuration in a project outside of the workspace does not produce an error in the
     * "Add Rule Set Configuration" wizard.
     */
    @Test
    public void validateWorkspaceConfigurationWithProjectOutsideWorkspace(@TempDir final Path folder) throws IOException {
        final Path ruleSetFile = createRuleSetFile(folder);

        final IProject project = mock(IProject.class);
        final IWorkspace workspace = mock(IWorkspace.class);
        final IWorkspaceRoot root = mock(IWorkspaceRoot.class);
        when(project.getWorkspace()).thenReturn(workspace);
        when(workspace.getRoot()).thenReturn(root);
        when(root.getProject(anyString())).thenReturn(project);
        when(project.getLocationURI()).thenReturn(ruleSetFile.getParent().toUri());

        final AddRuleSetConfigurationModel model = new AddRuleSetConfigurationModel(project);
        model.setWorkspaceTypeSelected(true);
        model.setName("X");
        model.setLocation("ProjectX/" + ruleSetFile.getName(ruleSetFile.getNameCount() - 1));
        final ValidationResult validationResult = new ValidationResult();

        model.validate(AddRuleSetConfigurationModel.LOCATION, validationResult);

        final Supplier<String> msg =
                () -> "The validation should not result in any errors if the project is located outside the workspace. First error: "
                        + validationResult.getFirstErrorMessage();
        assertFalse(validationResult.hasErrors(), msg);

    }

    public Path createRuleSetFile(final Path folder) throws IOException {
        final Path ruleSetFile = folder.resolve("AddRuleSetConfigurationModelTest.xml");
        try (InputStream in = AddRuleSetConfigurationModelTest.class.getResourceAsStream("AddRuleSetConfigurationModelTest.xml")) {
            Files.copy(in, ruleSetFile, StandardCopyOption.REPLACE_EXISTING);
        }
        return ruleSetFile;
    }

}

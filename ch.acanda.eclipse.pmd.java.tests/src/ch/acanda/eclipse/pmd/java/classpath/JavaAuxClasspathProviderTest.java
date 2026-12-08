package ch.acanda.eclipse.pmd.java.classpath;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import org.eclipse.core.resources.IFile;
import org.eclipse.core.resources.IProject;
import org.eclipse.core.resources.IProjectDescription;
import org.eclipse.core.resources.ResourcesPlugin;
import org.eclipse.core.runtime.CoreException;
import org.eclipse.core.runtime.IPath;
import org.eclipse.jdt.core.IClasspathEntry;
import org.eclipse.jdt.core.IJavaProject;
import org.eclipse.jdt.core.JavaCore;
import org.eclipse.jdt.core.JavaModelException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import net.sourceforge.pmd.lang.Language;
import net.sourceforge.pmd.lang.LanguageRegistry;

public class JavaAuxClasspathProviderTest {

    private final Language java = LanguageRegistry.PMD.getLanguageById("java");

    @BeforeEach
    public void setUp() throws CoreException, IOException {
        final IProject project = ResourcesPlugin.getWorkspace().getRoot().getProject("test");
        if (project.exists()) {
            project.close(null);
            project.delete(true, true, null);
        }
        project.create(null);
        project.open(null);
    }

    @AfterEach
    public void tearDown() throws CoreException {
        for (final IProject project : ResourcesPlugin.getWorkspace().getRoot().getProjects()) {
            project.close(null);
            project.delete(true, true, null);
        }
    }

    @Test
    public void shouldIncludeOutputFolder() throws CoreException {
        final IFile file = createTestFile();
        final List<String> actual = new JavaAuxClasspathProvider().getAuxClasspath(file, java).toList();
        final List<String> expected = List.of(absoluteOutputPath(file.getProject()));
        assertThat(actual).containsExactlyInAnyOrderElementsOf(expected);
    }

    @Test
    public void shouldIncludeProjectJRE(@TempDir final Path tempDir) throws CoreException, IOException {
        final String jre = createJre(tempDir, "jre21");
        final IFile file = createTestFile(library(jre));
        final List<String> actual = new JavaAuxClasspathProvider().getAuxClasspath(file, java).toList();
        final List<String> expected = List.of(
                absoluteOutputPath(file.getProject()),
                new File(jre).getAbsolutePath()
        );
        assertThat(actual).containsExactlyInAnyOrderElementsOf(expected);
    }

    @Test
    public void shouldIncludeLibrary() throws CoreException {
        final IClasspathEntry lib = library("/test/lib/foo.jar");
        final IFile file = createTestFile(lib);
        final List<String> actual = new JavaAuxClasspathProvider().getAuxClasspath(file, java).toList();
        final List<String> expected = List.of(
                absoluteOutputPath(file.getProject()),
                file.getProject().getWorkspace().getRoot().getFile(lib.getPath()).getRawLocation().toFile().getAbsolutePath()
        );
        assertThat(actual).containsExactlyInAnyOrderElementsOf(expected);
    }

    @Test
    public void shouldIncludeDependencyOutputFolder() throws CoreException {
        final IFile file = createTestFile(project("dependency"));
        final List<String> actual = new JavaAuxClasspathProvider().getAuxClasspath(file, java).toList();
        final List<String> expected = Stream.of(ResourcesPlugin.getWorkspace().getRoot().getProjects())
                .map(JavaAuxClasspathProviderTest::absoluteOutputPath).toList();
        assertThat(actual).containsExactlyInAnyOrderElementsOf(expected);
    }

    @Test
    public void shouldNotIncludeDependencyJRE(@TempDir final Path tempDir) throws CoreException, IOException {
        final String jre17 = createJre(tempDir, "jre17");
        final String jre21 = createJre(tempDir, "jre21");
        final IClasspathEntry dependencyProject = project("dependency", library(jre17));
        final IFile file = createTestFile(dependencyProject, library(jre21));
        final List<String> actual = new JavaAuxClasspathProvider().getAuxClasspath(file, java).toList();
        final Stream<String> outputPaths = Stream.of(ResourcesPlugin.getWorkspace().getRoot().getProjects())
                .map(JavaAuxClasspathProviderTest::absoluteOutputPath);
        final List<String> expected = Stream.concat(outputPaths, Stream.of(new File(jre21).getAbsolutePath())).toList();
        assertThat(actual).containsExactlyInAnyOrderElementsOf(expected);
    }

    @Test
    public void shouldIncludeDependencyLibrary() throws CoreException {
        final IClasspathEntry lib = library("/dependency/lib/bar.jar");
        final IClasspathEntry dependencyProject = project("dependency", lib);
        final IFile file = createTestFile(dependencyProject);
        final List<String> actual = new JavaAuxClasspathProvider().getAuxClasspath(file, java).toList();
        final Stream<String> outputPaths = Stream.of(ResourcesPlugin.getWorkspace().getRoot().getProjects())
                .map(JavaAuxClasspathProviderTest::absoluteOutputPath);
        final String dependencyLibPath =
                ResourcesPlugin.getWorkspace().getRoot().getFile(lib.getPath()).getRawLocation().toFile().getAbsolutePath();
        final List<String> expected = Stream.concat(outputPaths, Stream.of(dependencyLibPath)).toList();
        assertThat(actual).containsExactlyInAnyOrderElementsOf(expected);
    }

    @Test
    public void shouldInvalidateCacheWhenClasspathChanges(@TempDir final Path tempDir) throws CoreException, IOException {
        final String jre17 = createJre(tempDir, "jre17");
        final String jre21 = createJre(tempDir, "jre21");
        final IFile file = createTestFile(library(jre21));
        final JavaAuxClasspathProvider provider = new JavaAuxClasspathProvider();
        List<String> actual = provider.getAuxClasspath(file, java).toList();
        assertThat(actual).contains(new File(jre21).getAbsolutePath());
        JavaCore.create(file.getProject()).setRawClasspath(new IClasspathEntry[] { library(jre17) }, null);
        actual = provider.getAuxClasspath(file, java).toList();
        assertThat(actual).contains(new File(jre17).getAbsolutePath());
    }

    private static IFile createTestFile(final IClasspathEntry... classpath) throws CoreException {
        final IProject project = ResourcesPlugin.getWorkspace().getRoot().getProject("test");
        final IProjectDescription description = project.getDescription();
        description.setNatureIds(new String[] { JavaCore.NATURE_ID });
        project.setDescription(description, null);
        final IJavaProject javaProject = JavaCore.create(project);
        javaProject.setRawClasspath(classpath, null);
        return project.getFile("Test.java");
    }

    private static IClasspathEntry library(final String path) {
        return JavaCore.newLibraryEntry(new org.eclipse.core.runtime.Path(path), null, null);
    }

    private static IClasspathEntry project(final String name, final IClasspathEntry... classpath) throws CoreException {
        final IProject project = ResourcesPlugin.getWorkspace().getRoot().getProject(name);
        project.create(null);
        project.open(null);
        final IProjectDescription description = project.getDescription();
        description.setNatureIds(new String[] { JavaCore.NATURE_ID });
        project.setDescription(description, null);
        JavaCore.create(project).setRawClasspath(classpath, null);
        return JavaCore.newProjectEntry(project.getFullPath());
    }

    private static String absoluteOutputPath(final IProject project) {
        try {
            final IPath folder = JavaCore.create(project).getOutputLocation();
            return ResourcesPlugin.getWorkspace().getRoot().getFolder(folder).getRawLocation().makeAbsolute().toOSString();
        } catch (final JavaModelException e) {
            throw new AssertionError("Unable to get output location for project " + project.getName(), e);
        }
    }

    private String createJre(final Path directory, final String jreName) throws IOException {
        return createJar(Files.createDirectories(directory.resolve(jreName)), "jrt-fs.jar");
    }

    private String createJar(final Path directory, final String jarName) throws IOException {
        return Files.createFile(directory.resolve(jarName)).toAbsolutePath().toString();
    }

}
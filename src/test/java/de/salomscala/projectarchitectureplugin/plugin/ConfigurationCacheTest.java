package de.salomscala.projectarchitectureplugin.plugin;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.gradle.testkit.runner.BuildResult;
import org.gradle.testkit.runner.GradleRunner;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ConfigurationCacheTest {

    @TempDir
    Path projectDir;

    @BeforeEach
    void writeBuild() throws IOException {
        Files.writeString(this.projectDir.resolve("settings.gradle"), """
                rootProject.name = 'architecture-test'
                include 'bridge', 'legacy', 'support'
                """);
        for (final String name : new String[] {"bridge", "legacy", "support"}) {
            Files.createDirectory(this.projectDir.resolve(name));
        }
        Files.writeString(this.projectDir.resolve("build.gradle"), """
                plugins {
                    id 'projectarchitectureplugin'
                }
                allprojects {
                    configurations.create('architecture')
                }
                dependencies {
                    architecture project(':bridge')
                }
                project(':bridge') {
                    dependencies {
                        architecture project(':legacy')
                    }
                }
                project(':legacy') {
                    ext.legacy = true
                    dependencies {
                        architecture project(':support')
                    }
                }
                projectArchitectureDescription {
                    dimensions {
                        dimension('application') { projectNamePattern 'architecture-test' }
                        dimension('legacy') { projectCondition { it.ext.has('legacy') } }
                    }
                    rules {
                        forbidDimension 'application', 'legacy'
                        if (providers.gradleProperty('allowLegacy').isPresent()) {
                            allowDimensions 'application', 'legacy'
                        }
                    }
                }
                """);
    }

    @Test
    void listsDimensionsAndRulesOnCacheReuse() {
        final BuildResult first = this.runner("checkRules", "listDimensions", "listRules", "-PallowLegacy").build();
        assertTrue(first.getOutput().contains("Configuration cache entry stored."), first::getOutput);

        final BuildResult second = this.runner("checkRules", "listDimensions", "listRules", "-PallowLegacy").build();
        assertTrue(second.getOutput().contains("Reusing configuration cache."), second::getOutput);
        assertTrue(second.getOutput().contains("legacy Dependencies:"), second::getOutput);
        assertTrue(second.getOutput().contains("application-/->legacy Forbidden Dependencies:"), second::getOutput);
    }

    @Test
    void rejectsForbiddenTransitiveDependencyOnCacheReuse() {
        final BuildResult first = this.runner("checkRules").buildAndFail();
        assertTrue(first.getOutput().contains("Configuration cache entry stored."), first::getOutput);

        final BuildResult second = this.runner("checkRules").buildAndFail();
        assertTrue(second.getOutput().contains("Reusing configuration cache."), second::getOutput);
        assertTrue(second.getOutput().contains("The build contains the following forbidden dependencies:"),
                second::getOutput);
        assertTrue(second.getOutput().contains("root project 'architecture-test'--->project ':legacy'"),
                second::getOutput);
    }

    private GradleRunner runner(final String... tasks) {
        final List<String> arguments = new ArrayList<>(List.of(tasks));
        arguments.addAll(List.of("--configuration-cache", "--warning-mode=fail"));
        return GradleRunner.create().withProjectDir(this.projectDir.toFile()).withPluginClasspath()
                .withArguments(arguments);
    }
}

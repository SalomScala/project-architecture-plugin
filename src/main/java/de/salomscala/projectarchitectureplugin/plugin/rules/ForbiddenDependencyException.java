/*******************************************************************************
 * Copyright  2026 Marius Schultchen
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License. You may obtain a copy of the License at
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *******************************************************************************/
package de.salomscala.projectarchitectureplugin.plugin.rules;

import java.util.Set;

import de.salomscala.projectarchitectureplugin.plugin.dependencies.Dependency;

/**
 * Exception thrown when forbidden dependencies are found in the project.
 */
public final class ForbiddenDependencyException extends RuntimeException {
    private static final long serialVersionUID = 8003030628963621353L;

    /**
     * Constructor for the exception.
     *
     * @param forbiddenDependencies The set of found forbidden dependencies.
     */
    public ForbiddenDependencyException(final Set<Dependency> forbiddenDependencies) {
        this(forbiddenDependencies.stream().map(Dependency::toString).toList());
    }

    /**
     * Creates an exception from dependency descriptions without retaining project objects.
     *
     * @param forbiddenDependencies Descriptions of the forbidden dependencies.
     */
    ForbiddenDependencyException(final Iterable<String> forbiddenDependencies) {
        super(errorMessage(forbiddenDependencies));
    }

    /**
     * Creates a detailed error message from the set of forbidden dependencies.
     *
     * @param forbiddenDependencies The set of forbidden dependencies.
     * @return The formatted error message.
     */
    private static String errorMessage(final Iterable<String> forbiddenDependencies) {
        final StringBuilder builder = new StringBuilder("The build contains the following forbidden dependencies:\r\n");
        forbiddenDependencies
                .forEach((final String d) -> builder.append("   ").append(d).append("\r\n"));
        return builder.toString();
    }
}

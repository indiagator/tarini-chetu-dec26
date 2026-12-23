/**
 * Platform core: people, companies, roles, notifications, activity log. Owner: Group 5.
 *
 * <p>Everything here is private to this module except the {@code api} package. {@code allowedDependencies} is the agreed list
 * in docs/shared-data-model.md, section 7; a build test fails when code goes beyond it.
 */
@org.springframework.modulith.ApplicationModule(allowedDependencies = {"shared"})
package com.tarini.core;

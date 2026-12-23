/**
 * Trade facilitation: the documents a trade needs. Owner: Group 1.
 *
 * <p>Everything here is private to this module except the {@code api} package. {@code allowedDependencies} is the agreed list
 * in docs/shared-data-model.md, section 7; a build test fails when code goes beyond it.
 */
@org.springframework.modulith.ApplicationModule(allowedDependencies = {"shared", "core::api", "orders::api"})
package com.tarini.documents;

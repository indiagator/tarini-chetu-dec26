/**
 * Orders: enquiries, quotes and orders. Owner: Group 4.
 *
 * <p>Everything here is private to this module except the {@code api} package. {@code allowedDependencies} is the agreed list
 * in docs/shared-data-model.md, section 7; a build test fails when code goes beyond it.
 */
@org.springframework.modulith.ApplicationModule(allowedDependencies = {"shared", "core::api", "catalogue::api"})
package com.tarini.orders;

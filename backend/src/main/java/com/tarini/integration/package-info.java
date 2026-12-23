/**
 * Integration: search, dashboard and the joined-up product. Owner: Integration.
 *
 * <p>Everything here is private to this module except the {@code api} package. {@code allowedDependencies} is the agreed list
 * in docs/shared-data-model.md, section 7; a build test fails when code goes beyond it.
 */
@org.springframework.modulith.ApplicationModule(allowedDependencies = {"shared", "core::api", "catalogue::api", "orders::api", "documents::api", "logistics::api", "manpower::api", "machinery::api", "billing::api"})
package com.tarini.integration;

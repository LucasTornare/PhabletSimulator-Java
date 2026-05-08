/**
 * Provides a unified interface for accessing market data.
 *
 * <p>
 * This package implements the Facade design pattern to abstract the complexity
 * of multiple data sources (API services, local cache) from the user interface.
 * The UI components should only interact with this package, not the services directly.
 * </p>
 */
package ch.hevs.tradingLens.facade;
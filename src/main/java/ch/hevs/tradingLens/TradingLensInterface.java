
package ch.hevs.tradingLens;

import ch.hevs.phablet.os.ApplicationInterface;

/**
 * Application interface implementation for TradingLens.
 *
 * <p>
 * This class provides metadata about the TradingLens application
 * for integration with the Phablet operating system launcher.
 * </p>
 * AI has been used to code part of this code.
 */
public class TradingLensInterface extends ApplicationInterface {

    /**
     * Initializes the TradingLens application interface with metadata.
     */
    public TradingLensInterface() {
        this.Author = "Eliot";
        this.logoFile = "tradingLens.png";
        this.name = "Trading Lens";
        this.version = 1;
    }
}
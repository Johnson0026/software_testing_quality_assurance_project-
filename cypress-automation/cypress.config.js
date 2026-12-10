const { defineConfig } = require('cypress');

module.exports = defineConfig({
  e2e: {
    baseUrl: 'https://playground.wordpress.net',
    chromeWebSecurity: false,
    modifyObstructiveCode: false,
    defaultCommandTimeout: 30000,
    pageLoadTimeout: 90000,
    viewportWidth: 1440,
    viewportHeight: 900,
    video: false,
    screenshotOnRunFailure: true,
    screenshotsFolder: 'cypress/screenshots',
    setupNodeEvents(on, config) {
      on('before:browser:launch', (browser, launchOptions) => {
        if (browser.family === 'chromium') {
          launchOptions.args.push('--disable-site-isolation-trials');
          launchOptions.args.push('--disable-web-security');
        }
        return launchOptions;
      });
      return config;
    },
  },
});

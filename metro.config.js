const { getDefaultConfig } = require('expo/metro-config');

const defaultConfig = getDefaultConfig(__dirname);

if (!defaultConfig.resolver.assetExts.includes('webm')) {
  defaultConfig.resolver.assetExts.push('webm');
}

module.exports = defaultConfig;

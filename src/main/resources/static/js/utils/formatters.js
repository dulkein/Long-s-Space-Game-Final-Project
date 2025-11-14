/**
 * Utility functions for formatting character data
 */

/**
 * Returns emoji icon for a character class
 * @param {string} characterClass - The character class (WARRIOR, SORCERER)
 * @returns {string} HTML string with emoji icon
 */
export function getClassIcon(characterClass) {
    const icons = {
        'WARRIOR': '⚔️',
        'SORCERER': '🔮'
    };
    return icons[characterClass] || '👤';
}

/**
 * Returns human-readable name for a character class
 * @param {string} characterClass - The character class (WARRIOR, SORCERER)
 * @returns {string} Human-readable class name
 */
export function getClassName(characterClass) {
    const names = {
        'WARRIOR': 'Warrior',
        'SORCERER': 'Sorcerer'
    };
    return names[characterClass] || characterClass;
}

/**
 * Formats a property name for display (e.g., 'health' -> 'Health')
 * @param {string} property - The property name
 * @returns {string} Formatted property name
 */
export function formatPropertyName(property) {
    // Handle special cases
    const specialCases = {
        'mana': 'Mana',
        'healing': 'Healing',
        'stamina': 'Stamina',
        'defense': 'Defense'
    };

    if (specialCases[property]) {
        return specialCases[property];
    }

    // Default: capitalize first letter
    return property.charAt(0).toUpperCase() + property.slice(1);
}

/**
 * Converts level ordinal to display number (0-based to 1-based)
 * @param {number} levelOrdinal - The level ordinal (0, 1, 2, ...)
 * @returns {number} The display level number (1, 2, 3, ...)
 */
export function getLevelNumber(levelOrdinal) {
    return levelOrdinal + 1;
}

import { useEffect } from 'react';

/**
 * Hook to register global keyboard shortcuts.
 * @param {Object} keyMap - Map of key codes to callback functions. 
 * Example: { 'F2': handleAdd, 'Escape': handleClose }
 */
export const useGlobalShortcuts = (keyMap) => {
    useEffect(() => {
        const handleKeyDown = (event) => {
            const handler = keyMap[event.key];
            if (handler) {
                event.preventDefault();
                handler(event);
            }
        };

        window.addEventListener('keydown', handleKeyDown);
        return () => {
            window.removeEventListener('keydown', handleKeyDown);
        };
    }, [keyMap]);
};

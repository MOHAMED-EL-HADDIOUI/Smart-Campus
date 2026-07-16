import { useCallback, useRef } from 'react';

/**
 * Custom hook for accessibility features.
 * Provides focus management and screen reader announcements.
 */
export function useAccessibility() {
  const liveRegionRef = useRef<HTMLDivElement>(null);

  /**
   * Announce a message to screen readers.
   */
  const announce = useCallback((message: string, priority: 'polite' | 'assertive' = 'polite') => {
    if (liveRegionRef.current) {
      liveRegionRef.current.setAttribute('aria-live', priority);
      liveRegionRef.current.textContent = message;

      // Clear after announcement
      setTimeout(() => {
        if (liveRegionRef.current) {
          liveRegionRef.current.textContent = '';
        }
      }, 1000);
    }
  }, []);

  /**
   * Manage focus for dynamic content.
   */
  const manageFocus = useCallback((element: HTMLElement | null) => {
    if (element) {
      element.focus();
      element.setAttribute('tabindex', '-1');
    }
  }, []);

  /**
   * Trap focus within a container (for modals).
   */
  const trapFocus = useCallback((container: HTMLElement) => {
    const focusableElements = container.querySelectorAll<HTMLElement>(
      'button, [href], input, select, textarea, [tabindex]:not([tabindex="-1"])'
    );

    if (focusableElements.length === 0) return;

    const firstElement = focusableElements[0];
    const lastElement = focusableElements[focusableElements.length - 1];

    const handleKeyDown = (e: KeyboardEvent) => {
      if (e.key !== 'Tab') return;

      if (e.shiftKey) {
        if (document.activeElement === firstElement) {
          e.preventDefault();
          lastElement.focus();
        }
      } else {
        if (document.activeElement === lastElement) {
          e.preventDefault();
          firstElement.focus();
        }
      }
    };

    container.addEventListener('keydown', handleKeyDown);
    firstElement.focus();

    return () => container.removeEventListener('keydown', handleKeyDown);
  }, []);

  /**
   * Get ARIA attributes for interactive elements.
   */
  const getAriaAttributes = useCallback((
    label: string,
    describedBy?: string,
    expanded?: boolean,
    controls?: string
  ) => {
    const attrs: Record<string, any> = {
      'aria-label': label,
    };

    if (describedBy) {
      attrs['aria-describedby'] = describedBy;
    }
    if (expanded !== undefined) {
      attrs['aria-expanded'] = expanded;
    }
    if (controls) {
      attrs['aria-controls'] = controls;
    }

    return attrs;
  }, []);

  return {
    announce,
    manageFocus,
    trapFocus,
    getAriaAttributes,
    liveRegionRef,
  };
}

export default useAccessibility;

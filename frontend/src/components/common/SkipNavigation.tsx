import React from 'react';
import { Box, Link } from '@mui/material';

/**
 * Skip navigation link for keyboard accessibility.
 * Allows keyboard users to skip repetitive navigation links.
 */
const SkipNavigation: React.FC = () => {
  return (
    <Box
      component="nav"
      aria-label="Skip navigation"
      sx={{
        position: 'absolute',
        top: -100,
        left: 0,
        zIndex: 9999,
        '&:focus': {
          top: 0,
          left: 0,
          padding: 2,
          backgroundColor: 'primary.main',
          color: 'white',
          outline: 'none',
        },
      }}
    >
      <Link
        href="#main-content"
        sx={{
          color: 'inherit',
          textDecoration: 'none',
          '&:focus': {
            outline: '2px solid',
            outlineColor: 'primary.main',
          },
        }}
      >
        Skip to main content
      </Link>
    </Box>
  );
};

export default SkipNavigation;

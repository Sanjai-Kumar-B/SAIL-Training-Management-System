import React from 'react';

const Logo = ({ size = 'md', variant = 'full' }) => {
    const sizes = {
        sm: { height: 35, maxWidth: 140 },
        md: { height: 50, maxWidth: 180 },
        lg: { height: 70, maxWidth: 220 }
    };

    return (
        <div className="sidebar-logo">
            <img
                src="/sail-logo.png"
                alt="SAIL - Steel Authority of India Limited"
                style={{
                    ...sizes[size],
                    objectFit: 'contain',
                    filter: 'brightness(0) invert(1)' // Makes the logo white for dark blue background
                }}
            />
        </div>
    );
};

export default Logo;

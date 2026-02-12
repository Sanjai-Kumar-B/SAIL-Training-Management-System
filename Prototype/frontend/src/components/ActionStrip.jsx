import React from 'react';

export const ActionStrip = ({ actions }) => {
    return (
        <div className="fp-status-bar" style={{ position: 'fixed', bottom: 0, width: '100%', zIndex: 10 }}>
            {actions.map((act, idx) => (
                <span key={idx} style={{ marginRight: '16px' }}>
                    <strong>[{act.key}]</strong> {act.label}
                </span>
            ))}
        </div>
    );
};

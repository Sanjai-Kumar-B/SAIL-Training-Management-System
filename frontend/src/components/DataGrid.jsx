import React, { useState, useRef, useEffect } from 'react';
import classNames from 'classnames';

/**
 * FoxPro-style Data Grid
 * @param {Array} columns - [{ field, header, width }]
 * @param {Array} data - Array of row objects
 * @param {Function} onRowChange - (rowIndex, field, value) => void
 * @param {Function} onAddRow - () => void (Called when Enter pressed on last row)
 */
export const DataGrid = ({ columns, data, onRowChange, onAddRow }) => {
    const [activeCell, setActiveCell] = useState({ row: 0, col: 0 });
    const gridRef = useRef(null);

    // Focus management
    useEffect(() => {
        const input = gridRef.current?.querySelector(`[data-row="${activeCell.row}"][data-col="${activeCell.col}"]`);
        if (input) {
            input.focus();
        }
    }, [activeCell]);

    const handleKeyDown = (e, rowIndex, colIndex) => {
        switch (e.key) {
            case 'ArrowRight':
                e.preventDefault();
                if (colIndex < columns.length - 1) {
                    setActiveCell({ row: rowIndex, col: colIndex + 1 });
                }
                break;
            case 'ArrowLeft':
                e.preventDefault();
                if (colIndex > 0) {
                    setActiveCell({ row: rowIndex, col: colIndex - 1 });
                }
                break;
            case 'ArrowDown':
                e.preventDefault();
                if (rowIndex < data.length - 1) {
                    setActiveCell({ row: rowIndex + 1, col: colIndex });
                }
                break;
            case 'ArrowUp':
                e.preventDefault();
                if (rowIndex > 0) {
                    setActiveCell({ row: rowIndex - 1, col: colIndex });
                }
                break;
            case 'Enter':
                e.preventDefault();
                // Move right, then next row
                if (colIndex < columns.length - 1) {
                    setActiveCell({ row: rowIndex, col: colIndex + 1 });
                } else {
                    // End of row
                    if (rowIndex === data.length - 1) {
                        // Last row -> Add new
                        onAddRow && onAddRow();
                        setActiveCell({ row: rowIndex + 1, col: 0 }); // Focus will be valid after render
                    } else {
                        setActiveCell({ row: rowIndex + 1, col: 0 });
                    }
                }
                break;
            default:
                break;
        }
    };

    return (
        <div className="fp-grid-container" ref={gridRef}>
            {/* Header */}
            <div className="fp-grid-row" style={{ position: 'sticky', top: 0, zIndex: 1, backgroundColor: '#c0c0c0' }}>
                {columns.map((col, idx) => (
                    <div
                        key={idx}
                        className="fp-grid-cell fp-outset"
                        style={{ width: col.width || 100, fontWeight: 'bold', textAlign: 'center' }}
                    >
                        {col.header}
                    </div>
                ))}
            </div>

            {/* Body */}
            {data.map((row, rIdx) => (
                <div key={rIdx} className="fp-grid-row">
                    {columns.map((col, cIdx) => (
                        <div
                            key={`${rIdx}-${cIdx}`}
                            className="fp-grid-cell"
                            style={{ width: col.width || 100 }}
                        >
                            <input
                                className="fp-grid-input"
                                data-row={rIdx}
                                data-col={cIdx}
                                value={row[col.field] || ''}
                                onChange={(e) => onRowChange(rIdx, col.field, e.target.value)}
                                onKeyDown={(e) => handleKeyDown(e, rIdx, cIdx)}
                            />
                        </div>
                    ))}
                </div>
            ))}
        </div>
    );
};

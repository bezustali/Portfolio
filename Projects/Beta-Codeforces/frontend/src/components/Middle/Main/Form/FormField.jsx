import React from 'react';

const FormField = ({ label, children }) => (
    <div className="field">
        <div className="name">
            <label>{label}</label>
        </div>
        <div className="value">
            {children}
        </div>
    </div>
);

export default FormField;

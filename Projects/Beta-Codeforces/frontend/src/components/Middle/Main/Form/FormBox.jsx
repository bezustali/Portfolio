import React from 'react';

const FormBox = ({title, children, className}) => (
    <div className={className}>
        <div className="header">{title}</div>
        <div className="body">{children}</div>
    </div>
);

export default FormBox;

import React from 'react';

const ErrorBox = ({error}) => (
    error ? <div className="error">{error}</div> : null
);

export default ErrorBox;

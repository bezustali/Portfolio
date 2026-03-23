import React from 'react';
import {Navigate, useLocation} from 'react-router-dom';


const RequireAuth = ({login, page}) => {
    const location = useLocation();

    if (!login) {
        return <Navigate to="/enter" state={{from: location}} replace/>;
    }

    return page;
};

export default RequireAuth;

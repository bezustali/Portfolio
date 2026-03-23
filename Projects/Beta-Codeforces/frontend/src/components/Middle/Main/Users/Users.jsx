import React from "react";

const Users = ({users}) => {
    return (
        <div className="users datatable">
            <div className="caption">User</div>
            <table>
                <thead>
                <tr>
                    <th>Id</th>
                    <th>Login</th>
                    <th>Creation Time</th>
                </tr>
                </thead>
                <tbody>
                {users.map((user) =>
                    <tr>
                        <td className="id">{user.id}</td>
                        <td className="login">{user.login}</td>
                        <td className="creationTime">{user.creationTime}</td>
                    </tr>
                )}
                </tbody>
            </table>
        </div>
    )
}

export default Users;
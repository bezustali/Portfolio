import React from 'react';
import Post from "../Post/Post";

const Index = ({posts}) => {
    return (
        <div className="posts">
            {posts.map((post) => <Post post={post}></Post>)}
        </div>
    );
};

export default Index;